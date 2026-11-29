package urfu.backend.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Укажите имя пользователя")
        @Size(min = 4, max = 50, message = "Имя пользователя: от 4 до 50 символов")
        String username,
        @NotBlank(message = "Укажите email")
        @Email(message = "Некорректный email")
        String email,
        @NotBlank(message = "Укажите пароль")
        @Size(min = 8, message = "Пароль должен быть не короче 8 символов")
        String password
) {}
