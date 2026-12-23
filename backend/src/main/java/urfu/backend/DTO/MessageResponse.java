package urfu.backend.DTO;

import urfu.backend.models.UserRole;

import java.time.Instant;
import java.util.UUID;

public record MessageResponse(
        Long id,
        UUID conversationId,
        UUID senderId,
        UserRole senderRole,
        String text,
        Instant createdAt,
        boolean read
) {}
