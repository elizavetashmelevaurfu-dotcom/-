package urfu.backend.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import urfu.backend.models.Conversation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {

    Optional<Conversation> findByBuyerIdAndDeveloperId(UUID buyerId, UUID developerId);

    @EntityGraph(attributePaths = {"buyer", "developer"})
    List<Conversation> findByBuyerIdOrDeveloperIdOrderByLastMessageAtDescCreatedAtDesc(
            UUID buyerId, UUID developerId
    );
}
