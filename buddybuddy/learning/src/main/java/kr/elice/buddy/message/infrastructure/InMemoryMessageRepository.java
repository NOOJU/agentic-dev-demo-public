package kr.elice.buddy.message.infrastructure;

import kr.elice.buddy.message.domain.Message;
import kr.elice.buddy.message.domain.MessageRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class InMemoryMessageRepository implements MessageRepository {

    private final List<Message> store = new CopyOnWriteArrayList<>();

    @Override
    public Message save(Message message) {
        store.add(message);
        return message;
    }

    @Override
    public List<Message> findByConversationId(String conversationId) {
        return store.stream()
                .filter(m -> m.conversationId().equals(conversationId))
                .sorted(java.util.Comparator.comparing(Message::sentAt))
                .toList();
    }
}
