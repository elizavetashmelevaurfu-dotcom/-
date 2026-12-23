package urfu.backend.exciption;

public class InvalidChatException extends BusinessException {
    public InvalidChatException(String message) {
        super(message, "INVALID_CHAT");
    }
}
