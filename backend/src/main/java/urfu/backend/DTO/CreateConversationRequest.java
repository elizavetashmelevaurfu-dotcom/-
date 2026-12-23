package urfu.backend.DTO;

import java.util.UUID;

public record CreateConversationRequest(
        UUID developerId,
        Long questionnaireId,
        UUID complexId
) {}
