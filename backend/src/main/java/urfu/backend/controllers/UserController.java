package urfu.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import urfu.backend.DTO.RoleRequest;
import urfu.backend.DTO.UserResponse;
import urfu.backend.service.UserService;

@Tag(name = "User-controller")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "Текущий пользователь (включая роль)")
    @GetMapping("/me")
    public UserResponse me() {
        return userService.getCurrentUserInfo();
    }

    /**
     * Отдельный метод назначения роли: при регистрации роль равна NULL,
     * после входа клиент вызывает этот эндпоинт с ролью BUYER или DEVELOPER.
     */
    @Operation(summary = "ВАЖНО!!! Назначить роль текущему пользователю (BUYER, DEVELOPER)")
    @PatchMapping("/me/role")
    public UserResponse assignRole(@Valid @RequestBody RoleRequest request) {
        return userService.assignRole(request.role());
    }
}
