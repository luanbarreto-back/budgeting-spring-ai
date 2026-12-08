package dio.budgeting.infrastructure.ai;

import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

/**
 * Fluxo de voz completo: áudio -> texto -> IA (com tools) -> texto -> áudio.
 */
@Service
public class VoiceAssistantService {

    public record VoiceResult(String transcript, String answerText, byte[] audio) {
    }

    private final TranscriptionModel transcriptionModel;
    private final BudgetAssistant assistant;
    private final TextToSpeechModel textToSpeechModel;

    public VoiceAssistantService(TranscriptionModel transcriptionModel,
                                 BudgetAssistant assistant,
                                 TextToSpeechModel textToSpeechModel) {
        this.transcriptionModel = transcriptionModel;
        this.assistant = assistant;
        this.textToSpeechModel = textToSpeechModel;
    }

    public VoiceResult handle(String filename, byte[] audioBytes) {
        String transcript = transcribe(filename, audioBytes);
        if (transcript == null || transcript.isBlank()) {
            throw new VoiceProcessingException("Não consegui entender o áudio enviado.");
        }

        String answer = assistant.answer(transcript);

        return new VoiceResult(transcript, answer, speak(answer));
    }

    private String transcribe(String filename, byte[] audioBytes) {
        // O provedor identifica o formato pela extensão, então o nome do arquivo precisa existir.
        String name = (filename == null || filename.isBlank()) ? "audio.mp3" : filename;
        Resource resource = new ByteArrayResource(audioBytes) {
            @Override
            public String getFilename() {
                return name;
            }
        };
        try {
            return transcriptionModel.transcribe(resource);
        } catch (RuntimeException ex) {
            throw new VoiceProcessingException("Falha ao transcrever o áudio: " + ex.getMessage(), ex);
        }
    }

    private byte[] speak(String text) {
        try {
            return textToSpeechModel.call(text);
        } catch (RuntimeException ex) {
            throw new VoiceProcessingException("Falha ao gerar o áudio da resposta: " + ex.getMessage(), ex);
        }
    }
}
