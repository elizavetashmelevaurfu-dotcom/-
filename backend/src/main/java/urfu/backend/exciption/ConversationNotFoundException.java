package urfu.backend.exciption;

import java.util.UUID;

public class ConversationNotFoundException extends RuntimeException {
    public ConversationNotFoundException(UUID id) {
        super("Диалог не найден: id=" + id);
    }
}
