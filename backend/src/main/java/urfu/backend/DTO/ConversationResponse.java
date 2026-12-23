package urfu.backend.DTO;

import urfu.backend.models.UserRole;

import java.time.Instant;
import java.util.UUID;

public record ConversationResponse(
        UUID id,
        UUID counterpartId,
        String counterpartUsername,
        UserRole counterpartRole,
        String lastMessage,
        Instant lastMessageAt,
        long unreadCount,
        Instant createdAt
) {}
