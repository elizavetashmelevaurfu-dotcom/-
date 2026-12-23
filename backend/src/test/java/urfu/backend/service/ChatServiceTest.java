package urfu.backend.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import urfu.backend.DTO.ConversationResponse;
import urfu.backend.DTO.CreateConversationRequest;
import urfu.backend.DTO.MessageRequest;
import urfu.backend.DTO.MessageResponse;
import urfu.backend.exciption.InvalidChatException;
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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private ConversationRepository conversationRepository;
    @Mock
    private ChatMessageRepository messageRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private QuestionnaireRepository questionnaireRepository;
    @Mock
    private ResidentialComplexRepository residentialComplexRepository;

    private ChatService service;
    private User buyer;
    private User developer;

    @BeforeEach
    void setUp() {
        service = new ChatService(
                conversationRepository,
                messageRepository,
                userRepository,
                questionnaireRepository,
                residentialComplexRepository
        );
        buyer = user("buyer1", UserRole.BUYER);
        developer = user("developer1", UserRole.DEVELOPER);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void buyerCreatesConversationWithDeveloper() {
        authenticate(buyer);
        when(userRepository.findById(developer.getId())).thenReturn(Optional.of(developer));
        when(conversationRepository.findByBuyerIdAndDeveloperId(buyer.getId(), developer.getId()))
                .thenReturn(Optional.empty());
        when(conversationRepository.save(any(Conversation.class))).thenAnswer(invocation -> {
            Conversation conversation = invocation.getArgument(0);
            conversation.setId(UUID.randomUUID());
            return conversation;
        });

        ConversationResponse response = service.createConversation(
                new CreateConversationRequest(developer.getId(), null, null)
        );

        assertThat(response.counterpartId()).isEqualTo(developer.getId());
        assertThat(response.counterpartUsername()).isEqualTo("developer1");
        assertThat(response.counterpartRole()).isEqualTo(UserRole.DEVELOPER);
        assertThat(response.unreadCount()).isZero();
        verify(conversationRepository).save(any(Conversation.class));
    }

    @Test
    void createConversationReturnsExistingDialog() {
        authenticate(buyer);
        Conversation existing = conversation();
        when(userRepository.findById(developer.getId())).thenReturn(Optional.of(developer));
        when(conversationRepository.findByBuyerIdAndDeveloperId(buyer.getId(), developer.getId()))
                .thenReturn(Optional.of(existing));
        when(messageRepository.findTopByConversationIdOrderByIdDesc(existing.getId()))
                .thenReturn(Optional.of(message(10L, developer, "Последнее сообщение", Instant.now())));
        when(messageRepository.countByConversationIdAndSenderIdNot(existing.getId(), buyer.getId()))
                .thenReturn(2L);

        ConversationResponse response = service.createConversation(
                new CreateConversationRequest(developer.getId(), null, null)
        );

        assertThat(response.id()).isEqualTo(existing.getId());
        assertThat(response.lastMessage()).isEqualTo("Последнее сообщение");
        assertThat(response.unreadCount()).isEqualTo(2L);
        verify(conversationRepository, never()).save(any(Conversation.class));
    }

    @Test
    void buyerCannotCreateConversationWithNonDeveloper() {
        authenticate(buyer);
        User anotherBuyer = user("buyer2", UserRole.BUYER);
        when(userRepository.findById(anotherBuyer.getId())).thenReturn(Optional.of(anotherBuyer));

        assertThatThrownBy(() -> service.createConversation(
                new CreateConversationRequest(anotherBuyer.getId(), null, null)
        ))
                .isInstanceOf(InvalidChatException.class)
                .hasMessageContaining("не является застройщиком");

        verify(conversationRepository, never()).save(any(Conversation.class));
    }

    @Test
    void buyerNeedsDeveloperIdOrComplexId() {
        authenticate(buyer);

        assertThatThrownBy(() -> service.createConversation(
                new CreateConversationRequest(null, null, null)
        ))
                .isInstanceOf(InvalidChatException.class)
                .hasMessageContaining("Укажите застройщика или ЖК");
    }

    @Test
    void buyerCreatesConversationByComplexOwner() {
        authenticate(buyer);
        ResidentialComplex complex = new ResidentialComplex();
        complex.setId(UUID.randomUUID());
        complex.setOwner(developer);
        when(residentialComplexRepository.findById(complex.getId()))
                .thenReturn(Optional.of(complex));
        when(conversationRepository.findByBuyerIdAndDeveloperId(buyer.getId(), developer.getId()))
                .thenReturn(Optional.empty());
        when(conversationRepository.save(any(Conversation.class))).thenAnswer(invocation -> {
            Conversation conversation = invocation.getArgument(0);
            conversation.setId(UUID.randomUUID());
            return conversation;
        });

        ConversationResponse response = service.createConversation(
                new CreateConversationRequest(null, null, complex.getId())
        );

        assertThat(response.counterpartId()).isEqualTo(developer.getId());
        assertThat(response.counterpartRole()).isEqualTo(UserRole.DEVELOPER);
        verify(conversationRepository).save(any(Conversation.class));
    }

    @Test
    void buyerCannotStartChatForComplexWithoutOwner() {
        authenticate(buyer);
        ResidentialComplex complex = new ResidentialComplex();
        complex.setId(UUID.randomUUID());
        when(residentialComplexRepository.findById(complex.getId()))
                .thenReturn(Optional.of(complex));

        assertThatThrownBy(() -> service.createConversation(
                new CreateConversationRequest(null, null, complex.getId())
        ))
                .isInstanceOf(InvalidChatException.class)
                .hasMessageContaining("не указан застройщик");

        verify(conversationRepository, never()).save(any(Conversation.class));
    }

    @Test
    void buyerGetsNotFoundForUnknownDeveloper() {
        authenticate(buyer);
        UUID unknownId = UUID.randomUUID();
        when(userRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createConversation(
                new CreateConversationRequest(unknownId, null, null)
        ))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining(unknownId.toString());
    }

    @Test
    void developerCreatesConversationFromActiveQuestionnaire() {
        authenticate(developer);
        Questionnaire questionnaire = questionnaire(5L, buyer, true);
        when(questionnaireRepository.findById(5L)).thenReturn(Optional.of(questionnaire));
        when(conversationRepository.findByBuyerIdAndDeveloperId(buyer.getId(), developer.getId()))
                .thenReturn(Optional.empty());
        when(conversationRepository.save(any(Conversation.class))).thenAnswer(invocation -> {
            Conversation conversation = invocation.getArgument(0);
            conversation.setId(UUID.randomUUID());
            return conversation;
        });

        ConversationResponse response = service.createConversation(
                new CreateConversationRequest(null, 5L, null)
        );

        assertThat(response.counterpartId()).isEqualTo(buyer.getId());
        assertThat(response.counterpartRole()).isEqualTo(UserRole.BUYER);
        verify(conversationRepository).save(any(Conversation.class));
    }

    @Test
    void developerCannotCreateConversationFromInactiveQuestionnaire() {
        authenticate(developer);
        Questionnaire questionnaire = questionnaire(5L, buyer, false);
        when(questionnaireRepository.findById(5L)).thenReturn(Optional.of(questionnaire));

        assertThatThrownBy(() -> service.createConversation(
                new CreateConversationRequest(null, 5L, null)
        ))
                .isInstanceOf(InvalidChatException.class)
                .hasMessageContaining("Анкета неактивна");

        verify(conversationRepository, never()).save(any(Conversation.class));
    }

    @Test
    void developerNeedsQuestionnaireId() {
        authenticate(developer);

        assertThatThrownBy(() -> service.createConversation(
                new CreateConversationRequest(null, null, null)
        ))
                .isInstanceOf(InvalidChatException.class)
                .hasMessageContaining("из активной анкеты");
    }

    @Test
    void participantSendsMessageAndUpdatesLastMessageAt() {
        authenticate(buyer);
        Conversation conversation = conversation();
        when(conversationRepository.findById(conversation.getId()))
                .thenReturn(Optional.of(conversation));
        when(messageRepository.save(any(ChatMessage.class))).thenAnswer(invocation -> {
            ChatMessage message = invocation.getArgument(0);
            message.setId(100L);
            return message;
        });

        MessageResponse response = service.sendMessage(
                conversation.getId(), new MessageRequest("  Привет  ")
        );

        assertThat(response.id()).isEqualTo(100L);
        assertThat(response.text()).isEqualTo("Привет");
        assertThat(response.senderId()).isEqualTo(buyer.getId());
        assertThat(response.senderRole()).isEqualTo(UserRole.BUYER);
        assertThat(response.read()).isFalse();
        assertThat(conversation.getLastMessageAt()).isEqualTo(response.createdAt());
        verify(messageRepository).save(any(ChatMessage.class));
    }

    @Test
    void nonParticipantCannotSendMessage() {
        User stranger = user("stranger", UserRole.BUYER);
        authenticate(stranger);
        Conversation conversation = conversation();
        when(conversationRepository.findById(conversation.getId()))
                .thenReturn(Optional.of(conversation));

        assertThatThrownBy(() -> service.sendMessage(
                conversation.getId(), new MessageRequest("Чужое сообщение")
        ))
                .isInstanceOf(AccessDeniedException.class);

        verify(messageRepository, never()).save(any(ChatMessage.class));
    }

    @Test
    void getMessagesReturnsMessagesInAscendingOrder() {
        authenticate(buyer);
        Conversation conversation = conversation();
        ChatMessage first = message(1L, developer, "Первое", Instant.now().minusSeconds(10));
        ChatMessage second = message(2L, buyer, "Второе", Instant.now());
        when(conversationRepository.findById(conversation.getId()))
                .thenReturn(Optional.of(conversation));
        when(messageRepository.findByConversationIdOrderByIdDesc(eq(conversation.getId()), any(Pageable.class)))
                .thenReturn(List.of(second, first));

        List<MessageResponse> result = service.getMessages(
                conversation.getId(), null, null, 30
        );

        assertThat(result).extracting(MessageResponse::text)
                .containsExactly("Первое", "Второе");
    }

    @Test
    void getMessagesRejectsInvalidLimitAndConflictingCursors() {
        authenticate(buyer);
        Conversation conversation = conversation();
        when(conversationRepository.findById(conversation.getId()))
                .thenReturn(Optional.of(conversation));

        assertThatThrownBy(() -> service.getMessages(conversation.getId(), null, null, 0))
                .isInstanceOf(InvalidChatException.class)
                .hasMessageContaining("Лимит");
        assertThatThrownBy(() -> service.getMessages(conversation.getId(), 10L, 20L, 30))
                .isInstanceOf(InvalidChatException.class)
                .hasMessageContaining("beforeId");
    }

    @Test
    void markReadUpdatesCurrentParticipantMarker() {
        authenticate(buyer);
        Conversation conversation = conversation();
        when(conversationRepository.findById(conversation.getId()))
                .thenReturn(Optional.of(conversation));

        service.markRead(conversation.getId());

        assertThat(conversation.getBuyerLastReadAt()).isNotNull();
        assertThat(conversation.getDeveloperLastReadAt()).isNull();
    }

    @Test
    void listReturnsCounterpartLastMessageAndUnreadCount() {
        authenticate(buyer);
        Conversation conversation = conversation();
        when(conversationRepository.findByBuyerIdOrDeveloperIdOrderByLastMessageAtDescCreatedAtDesc(
                buyer.getId(), buyer.getId()
        )).thenReturn(List.of(conversation));
        when(messageRepository.findTopByConversationIdOrderByIdDesc(conversation.getId()))
                .thenReturn(Optional.of(message(10L, developer, "Последнее", Instant.now())));
        when(messageRepository.countByConversationIdAndSenderIdNot(conversation.getId(), buyer.getId()))
                .thenReturn(3L);

        List<ConversationResponse> result = service.listConversations();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().counterpartId()).isEqualTo(developer.getId());
        assertThat(result.getFirst().lastMessage()).isEqualTo("Последнее");
        assertThat(result.getFirst().unreadCount()).isEqualTo(3L);
    }

    @Test
    void unreadCountSumsAllConversations() {
        authenticate(buyer);
        Conversation conversation = conversation();
        when(conversationRepository.findByBuyerIdOrDeveloperIdOrderByLastMessageAtDescCreatedAtDesc(
                buyer.getId(), buyer.getId()
        )).thenReturn(List.of(conversation));
        when(messageRepository.countByConversationIdAndSenderIdNot(conversation.getId(), buyer.getId()))
                .thenReturn(4L);

        assertThat(service.getUnreadCount().unreadCount()).isEqualTo(4L);
    }

    private void authenticate(User user) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user.getUsername(), null, List.of())
        );
        when(userRepository.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
    }

    private static User user(String username, UserRole role) {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setRole(role);
        return user;
    }

    private Conversation conversation() {
        Conversation conversation = new Conversation();
        conversation.setId(UUID.randomUUID());
        conversation.setBuyer(buyer);
        conversation.setDeveloper(developer);
        Instant now = Instant.now();
        conversation.setCreatedAt(now);
        conversation.setLastMessageAt(now);
        return conversation;
    }

    private static Questionnaire questionnaire(Long id, User user, boolean active) {
        Questionnaire questionnaire = new Questionnaire();
        questionnaire.setId(id);
        questionnaire.setUser(user);
        questionnaire.setActive(active);
        return questionnaire;
    }

    private static ChatMessage message(Long id, User sender, String text, Instant createdAt) {
        ChatMessage message = new ChatMessage();
        message.setId(id);
        message.setSender(sender);
        message.setText(text);
        message.setCreatedAt(createdAt);
        return message;
    }
}
