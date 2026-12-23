package urfu.backend.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import urfu.backend.models.ChatMessage;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    Optional<ChatMessage> findTopByConversationIdOrderByIdDesc(UUID conversationId);

    List<ChatMessage> findByConversationIdOrderByIdDesc(UUID conversationId, Pageable pageable);

    List<ChatMessage> findByConversationIdAndIdLessThanOrderByIdDesc(
            UUID conversationId, Long id, Pageable pageable
    );

    List<ChatMessage> findByConversationIdAndIdGreaterThanOrderByIdAsc(
            UUID conversationId, Long id, Pageable pageable
    );

    long countByConversationIdAndSenderIdNot(UUID conversationId, UUID senderId);

    long countByConversationIdAndSenderIdNotAndCreatedAtAfter(
            UUID conversationId, UUID senderId, Instant createdAt
    );
}
