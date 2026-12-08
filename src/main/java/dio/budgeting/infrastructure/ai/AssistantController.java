package dio.budgeting.infrastructure.ai;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {

    public record TextCommand(@NotBlank(message = "message é obrigatória") String message) {
    }

    public record TextAnswer(String answer) {
    }

    private static final MediaType AUDIO_MPEG = MediaType.parseMediaType("audio/mpeg");

    private final VoiceAssistantService voiceAssistant;
    private final BudgetAssistant budgetAssistant;

    public AssistantController(VoiceAssistantService voiceAssistant, BudgetAssistant budgetAssistant) {
        this.voiceAssistant = voiceAssistant;
        this.budgetAssistant = budgetAssistant;
    }

    /**
     * Fluxo principal: recebe um áudio (campo "file") e devolve a resposta em MP3.
     * A transcrição e o texto da resposta vão nos headers (URL-encoded, pois têm acentos).
     */
    @PostMapping(value = "/voice", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> voice(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Envie um arquivo de áudio no campo 'file'.");
        }

        VoiceAssistantService.VoiceResult result = voiceAssistant.handle(file.getOriginalFilename(), file.getBytes());

        return ResponseEntity.ok()
                .contentType(AUDIO_MPEG)
                .header("X-Transcript", encode(result.transcript()))
                .header("X-Answer-Text", encode(result.answerText()))
                .body(result.audio());
    }

    /** Mesmo fluxo, mas só com texto: ótimo para testar as tools sem gastar com áudio. */
    @PostMapping("/text")
    public TextAnswer text(@Valid @RequestBody TextCommand command) {
        return new TextAnswer(budgetAssistant.answer(command.message()));
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
