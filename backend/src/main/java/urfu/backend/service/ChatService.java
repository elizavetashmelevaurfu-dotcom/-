package urfu.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import urfu.backend.DTO.ConversationResponse;
import urfu.backend.DTO.CreateConversationRequest;
import urfu.backend.DTO.MessageRequest;
import urfu.backend.DTO.MessageResponse;
import urfu.backend.DTO.UnreadResponse;
import urfu.backend.exciption.ConversationNotFoundException;
import urfu.backend.exciption.InvalidChatException;
import urfu.backend.exciption.QuestionnaireNotFoundException;
import urfu.backend.exciption.ResidentialComplexNotFoundException;
import urfu.backend.exciption.UserNotFoundException;
import urfu.backend.models.ChatMessage;
import urfu.backend.models.Conversation;
import urfu.backend.models.Questionnaire;
import urfu.backend.models.ResidentialComplex;
import urfu.backend.models.User;
import urfu.backend.models.UserRole;
import urfu.backend.repository.ChatMessageRepository;
import urfu.backend.repository.ConversationRepository;
import urfu.backend.repository.QuestionnaireRepository;
import urfu.backend.repository.ResidentialComplexRepository;
import urfu.backend.repository.UserRepository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('BUYER', 'DEVELOPER')")
public class ChatService {

    private static final int DEFAULT_PAGE_SIZE = 30;
    private static final int MAX_PAGE_SIZE = 100;

    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;
    private final UserRepository userRepository;
    private final QuestionnaireRepository questionnaireRepository;
    private final ResidentialComplexRepository residentialComplexRepository;

    /**
     * Создаёт диалог или возвращает уже существующий для пары buyer + developer.
     *
     * Покупатель указывает developerId, застройщик — questionnaireId
     * (диалог начинается из активной анкеты покупателя).
     */
    @Transactional
    public ConversationResponse createConversation(CreateConversationRequest request) {
        User current = getCurrentUser();
        User buyer;
        User developer;

        if (current.getRole() == UserRole.BUYER) {
            buyer = current;
            developer = resolveDeveloperForBuyer(request);
        } else if (current.getRole() == UserRole.DEVELOPER) {
            developer = current;
            buyer = resolveBuyerForDeveloper(request);
        } else {
            throw new AccessDeniedException("Для чата нужна роль BUYER или DEVELOPER");
        }

        if (buyer.getId().equals(developer.getId())) {
            throw new InvalidChatException("Нельзя создать диалог с самим собой");
        }

        Conversation conversation = conversationRepository
                .findByBuyerIdAndDeveloperId(buyer.getId(), developer.getId())
                .orElseGet(() -> {
                    Conversation created = new Conversation();
                    created.setBuyer(buyer);
                    created.setDeveloper(developer);
                    Instant now = Instant.now();
                    created.setCreatedAt(now);
                    created.setLastMessageAt(now);
                    return conversationRepository.save(created);
                });

        return toConversationResponse(conversation, current);
    }

    @Transactional(readOnly = true)
    public List<ConversationResponse> listConversations() {
        User current = getCurrentUser();
        return conversationRepository
                .findByBuyerIdOrDeveloperIdOrderByLastMessageAtDescCreatedAtDesc(
                        current.getId(), current.getId()
                )
                .stream()
                .map(conversation -> toConversationResponse(conversation, current))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MessageResponse> getMessages(
            UUID conversationId, Long beforeId, Long afterId, Integer limit
    ) {
        User current = getCurrentUser();
        Conversation conversation = findConversation(conversationId);
        checkParticipant(conversation, current);

        int pageSize = limit == null ? DEFAULT_PAGE_SIZE : limit;
        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
            throw new InvalidChatException("Лимит сообщений должен быть от 1 до " + MAX_PAGE_SIZE);
        }
        if (beforeId != null && afterId != null) {
            throw new InvalidChatException("Нельзя одновременно указать beforeId и afterId");
        }

        Pageable pageable = PageRequest.of(0, pageSize);
        List<ChatMessage> messages;
        boolean ascending = false;

        if (afterId != null) {
            messages = messageRepository.findByConversationIdAndIdGreaterThanOrderByIdAsc(
                    conversationId, afterId, pageable
            );
            ascending = true;
        } else if (beforeId != null) {
            messages = messageRepository.findByConversationIdAndIdLessThanOrderByIdDesc(
                    conversationId, beforeId, pageable
            );
        } else {
            messages = messageRepository.findByConversationIdOrderByIdDesc(conversationId, pageable);
        }

        if (!ascending) {
            List<ChatMessage> ordered = new ArrayList<>(messages);
            Collections.reverse(ordered);
            messages = ordered;
        }

        return messages.stream()
                .map(message -> toMessageResponse(message, conversation))
                .toList();
    }

    @Transactional
    public MessageResponse sendMessage(UUID conversationId, MessageRequest request) {
        User current = getCurrentUser();
        Conversation conversation = findConversation(conversationId);
        checkParticipant(conversation, current);

        String text = request == null || request.text() == null
                ? ""
                : request.text().trim();
        if (text.isEmpty()) {
            throw new InvalidChatException("Сообщение не может быть пустым");
        }

        ChatMessage message = new ChatMessage();
        message.setConversation(conversation);
        message.setSender(current);
        message.setText(text);
        message.setCreatedAt(Instant.now());

        ChatMessage saved = messageRepository.save(message);
        conversation.setLastMessageAt(saved.getCreatedAt());

        return toMessageResponse(saved, conversation);
    }

    @Transactional
    public void markRead(UUID conversationId) {
        User current = getCurrentUser();
        Conversation conversation = findConversation(conversationId);
        checkParticipant(conversation, current);

        Instant now = Instant.now();
        if (conversation.getBuyer().getId().equals(current.getId())) {
            conversation.setBuyerLastReadAt(now);
        } else {
            conversation.setDeveloperLastReadAt(now);
        }
    }

    @Transactional(readOnly = true)
    public UnreadResponse getUnreadCount() {
        User current = getCurrentUser();
        long unread = conversationRepository
                .findByBuyerIdOrDeveloperIdOrderByLastMessageAtDescCreatedAtDesc(
                        current.getId(), current.getId()
                )
                .stream()
                .mapToLong(conversation -> unreadCount(conversation, current))
                .sum();
        return new UnreadResponse(unread);
    }

    private User resolveDeveloperForBuyer(CreateConversationRequest request) {
        if (request.questionnaireId() != null) {
            throw new InvalidChatException("Для покупателя укажите developerId или complexId");
        }
        if (request.developerId() == null && request.complexId() == null) {
            throw new InvalidChatException("Укажите застройщика или ЖК");
        }
        if (request.developerId() != null && request.complexId() != null) {
            throw new InvalidChatException("Укажите либо developerId, либо complexId");
        }

        if (request.complexId() != null) {
            ResidentialComplex complex = residentialComplexRepository.findById(request.complexId())
                    .orElseThrow(() -> new ResidentialComplexNotFoundException(request.complexId()));
            User owner = complex.getOwner();
            if (owner == null) {
                throw new InvalidChatException("У ЖК не указан застройщик");
            }
            if (owner.getRole() != UserRole.DEVELOPER) {
                throw new InvalidChatException("Владелец ЖК не является застройщиком");
            }
            return owner;
        }

        User developer = userRepository.findById(request.developerId())
                .orElseThrow(() -> new UserNotFoundException(request.developerId()));
        if (developer.getRole() != UserRole.DEVELOPER) {
            throw new InvalidChatException("Пользователь не является застройщиком");
        }
        return developer;
    }

    private User resolveBuyerForDeveloper(CreateConversationRequest request) {
        if (request.questionnaireId() == null) {
            throw new InvalidChatException(
                    "Застройщик может начать диалог только из активной анкеты покупателя"
            );
        }
        if (request.developerId() != null) {
            throw new InvalidChatException("Застройщику не нужно указывать developerId");
        }
        if (request.complexId() != null) {
            throw new InvalidChatException("Застройщику не нужно указывать complexId");
        }

        Questionnaire questionnaire = questionnaireRepository.findById(request.questionnaireId())
                .orElseThrow(() -> new QuestionnaireNotFoundException(request.questionnaireId()));
        if (Boolean.FALSE.equals(questionnaire.getActive())) {
            throw new InvalidChatException("Анкета неактивна");
        }

        User buyer = questionnaire.getUser();
        if (buyer == null) {
            throw new InvalidChatException("У анкеты нет покупателя");
        }
        if (buyer.getRole() != UserRole.BUYER) {
            throw new InvalidChatException("Пользователь анкеты не является покупателем");
        }
        return buyer;
    }

    private ConversationResponse toConversationResponse(Conversation conversation, User viewer) {
        User counterpart = conversation.getBuyer().getId().equals(viewer.getId())
                ? conversation.getDeveloper()
                : conversation.getBuyer();

        String lastMessage = messageRepository
                .findTopByConversationIdOrderByIdDesc(conversation.getId())
                .map(ChatMessage::getText)
                .orElse(null);

        return new ConversationResponse(
                conversation.getId(),
                counterpart.getId(),
                counterpart.getUsername(),
                counterpart.getRole(),
                lastMessage,
                conversation.getLastMessageAt(),
                unreadCount(conversation, viewer),
                conversation.getCreatedAt()
        );
    }

    private MessageResponse toMessageResponse(ChatMessage message, Conversation conversation) {
        Instant readAt = message.getSender().getId().equals(conversation.getBuyer().getId())
                ? conversation.getDeveloperLastReadAt()
                : conversation.getBuyerLastReadAt();
        boolean read = readAt != null && !readAt.isBefore(message.getCreatedAt());

        return new MessageResponse(
                message.getId(),
                conversation.getId(),
                message.getSender().getId(),
                message.getSender().getRole(),
                message.getText(),
                message.getCreatedAt(),
                read
        );
    }

    private long unreadCount(Conversation conversation, User viewer) {
        Instant lastReadAt = conversation.getBuyer().getId().equals(viewer.getId())
                ? conversation.getBuyerLastReadAt()
                : conversation.getDeveloperLastReadAt();

        if (lastReadAt == null) {
            return messageRepository.countByConversationIdAndSenderIdNot(
                    conversation.getId(), viewer.getId()
            );
        }
        return messageRepository.countByConversationIdAndSenderIdNotAndCreatedAtAfter(
                conversation.getId(), viewer.getId(), lastReadAt
        );
    }

    private Conversation findConversation(UUID id) {
        return conversationRepository.findById(id)
                .orElseThrow(() -> new ConversationNotFoundException(id));
    }

    private void checkParticipant(Conversation conversation, User user) {
        boolean isBuyer = conversation.getBuyer() != null
                && conversation.getBuyer().getId().equals(user.getId());
        boolean isDeveloper = conversation.getDeveloper() != null
                && conversation.getDeveloper().getId().equals(user.getId());
        if (!isBuyer && !isDeveloper) {
            throw new AccessDeniedException("Вы не участник этого диалога");
        }
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found in DB"));
    }
}
