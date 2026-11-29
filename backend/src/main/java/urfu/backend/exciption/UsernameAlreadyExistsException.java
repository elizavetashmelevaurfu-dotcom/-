package urfu.backend.exciption;

public class UsernameAlreadyExistsException extends BusinessException {
    public UsernameAlreadyExistsException(String username) {
        super("Имя пользователя '%s' уже занято".formatted(username), "USERNAME_ALREADY_EXISTS");
    }
}
