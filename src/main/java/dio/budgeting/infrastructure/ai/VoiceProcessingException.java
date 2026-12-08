package dio.budgeting.infrastructure.ai;

public class VoiceProcessingException extends RuntimeException {

    public VoiceProcessingException(String message, Throwable cause) {
        super(message, cause);
    }

    public VoiceProcessingException(String message) {
        super(message);
    }
}
