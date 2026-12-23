package urfu.backend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import urfu.backend.DTO.ConversationResponse;
import urfu.backend.DTO.CreateConversationRequest;
import urfu.backend.DTO.MessageRequest;
import urfu.backend.DTO.MessageResponse;
import urfu.backend.DTO.UnreadResponse;
import urfu.backend.exciption.ConversationNotFoundException;
import urfu.backend.exciption.GlobalExceptionHandler;
import urfu.backend.models.UserRole;
import urfu.backend.service.ChatService;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ChatControllerTest {

    @Mock
    private ChatService chatService;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ChatController(chatService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void listReturnsConversations() throws Exception {
        when(chatService.listConversations()).thenReturn(List.of(conversationResponse()));

        mockMvc.perform(get("/api/chats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].counterpartUsername").value("developer1"))
                .andExpect(jsonPath("$[0].unreadCount").value(2));
    }

    @Test
    void createConversationReturnsDialog() throws Exception {
        UUID developerId = UUID.randomUUID();
        ConversationResponse response = conversationResponse();
        when(chatService.createConversation(any(CreateConversationRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/chats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"developerId\":\"%s\"}".formatted(developerId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(response.id().toString()));
    }

    @Test
    void getMessagesPassesPagingParameters() throws Exception {
        UUID conversationId = UUID.randomUUID();
        when(chatService.getMessages(conversationId, 10L, null, 20))
                .thenReturn(List.of(messageResponse(conversationId)));

        mockMvc.perform(get("/api/chats/{id}/messages", conversationId)
                        .param("beforeId", "10")
                        .param("limit", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].text").value("Привет"));

        verify(chatService).getMessages(conversationId, 10L, null, 20);
    }

    @Test
    void sendMessageReturnsCreated() throws Exception {
        UUID conversationId = UUID.randomUUID();
        when(chatService.sendMessage(eq(conversationId), any(MessageRequest.class)))
                .thenReturn(messageResponse(conversationId));

        mockMvc.perform(post("/api/chats/{id}/messages", conversationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Привет\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.text").value("Привет"));
    }

    @Test
    void sendMessageRejectsBlankText() throws Exception {
        UUID conversationId = UUID.randomUUID();

        mockMvc.perform(post("/api/chats/{id}/messages", conversationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Сообщение не может быть пустым"));

        verifyNoInteractions(chatService);
    }

    @Test
    void markReadReturnsNoContent() throws Exception {
        UUID conversationId = UUID.randomUUID();

        mockMvc.perform(post("/api/chats/{id}/read", conversationId))
                .andExpect(status().isNoContent());

        verify(chatService).markRead(conversationId);
    }

    @Test
    void unreadReturnsCount() throws Exception {
        when(chatService.getUnreadCount()).thenReturn(new UnreadResponse(3));

        mockMvc.perform(get("/api/chats/unread"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(3));
    }

    @Test
    void conversationNotFoundMapsToNotFound() throws Exception {
        UUID conversationId = UUID.randomUUID();
        when(chatService.getMessages(conversationId, null, null, 30))
                .thenThrow(new ConversationNotFoundException(conversationId));

        mockMvc.perform(get("/api/chats/{id}/messages", conversationId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void accessDeniedMapsToForbidden() throws Exception {
        when(chatService.listConversations()).thenThrow(new AccessDeniedException("denied"));

        mockMvc.perform(get("/api/chats"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Нет доступа к этому ресурсу"));
    }

    private static ConversationResponse conversationResponse() {
        return new ConversationResponse(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "developer1",
                UserRole.DEVELOPER,
                "Последнее сообщение",
                Instant.now(),
                2L,
                Instant.now()
        );
    }

    private static MessageResponse messageResponse(UUID conversationId) {
        return new MessageResponse(
                1L,
                conversationId,
                UUID.randomUUID(),
                UserRole.BUYER,
                "Привет",
                Instant.now(),
                false
        );
    }
}
