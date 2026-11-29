package urfu.backend.exciption;

public class EmailAlreadyExistsException extends BusinessException {
    public EmailAlreadyExistsException(String email) {
        super("Пользователь с email '%s' уже зарегистрирован".formatted(email), "EMAIL_ALREADY_EXISTS");
    }
}
