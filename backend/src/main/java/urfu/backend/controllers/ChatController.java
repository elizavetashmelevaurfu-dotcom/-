package urfu.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import urfu.backend.DTO.ConversationResponse;
import urfu.backend.DTO.CreateConversationRequest;
import urfu.backend.DTO.MessageRequest;
import urfu.backend.DTO.MessageResponse;
import urfu.backend.DTO.UnreadResponse;
import urfu.backend.service.ChatService;

import java.util.List;
import java.util.UUID;

@Tag(name = "Chat-controller")
@RestController
@RequestMapping("/api/chats")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @Operation(summary = "Диалоги текущего пользователя")
    @GetMapping
    public List<ConversationResponse> listConversations() {
        return chatService.listConversations();
    }

    @Operation(summary = "Создать или получить существующий диалог")
    @PostMapping
    public ConversationResponse createConversation(
            @RequestBody CreateConversationRequest request
    ) {
        return chatService.createConversation(request);
    }

    @Operation(summary = "История сообщений диалога")
    @GetMapping("/{id}/messages")
    public List<MessageResponse> getMessages(
            @PathVariable UUID id,
            @RequestParam(required = false) Long beforeId,
            @RequestParam(required = false) Long afterId,
            @RequestParam(defaultValue = "30") Integer limit
    ) {
        return chatService.getMessages(id, beforeId, afterId, limit);
    }

    @Operation(summary = "Отправить сообщение")
    @PostMapping("/{id}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse sendMessage(
            @PathVariable UUID id,
            @Valid @RequestBody MessageRequest request
    ) {
        return chatService.sendMessage(id, request);
    }

    @Operation(summary = "Отметить диалог прочитанным")
    @PostMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(@PathVariable UUID id) {
        chatService.markRead(id);
    }

    @Operation(summary = "Количество непрочитанных сообщений")
    @GetMapping("/unread")
    public UnreadResponse unread() {
        return chatService.getUnreadCount();
    }
}
