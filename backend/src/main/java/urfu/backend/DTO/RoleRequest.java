package urfu.backend.DTO;

import jakarta.validation.constraints.NotNull;
import urfu.backend.models.UserRole;

public record RoleRequest(
        @NotNull(message = "Укажите роль: BUYER (покупатель) или DEVELOPER (застройщик)")
        UserRole role
) {}
