package urfu.backend.DTO;

import urfu.backend.models.UserRole;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String username,
        String email,
        UserRole role
) {}
