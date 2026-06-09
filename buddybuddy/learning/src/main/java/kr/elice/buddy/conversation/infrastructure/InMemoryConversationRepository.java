package kr.elice.buddy.conversation.infrastructure;

import kr.elice.buddy.conversation.domain.Conversation;
import kr.elice.buddy.conversation.domain.ConversationRepository;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryConversationRepository implements ConversationRepository {

    private final Map<String, Conversation> store = new ConcurrentHashMap<>();

    @Override
    public Conversation save(Conversation conversation) {
        store.put(conversation.id(), conversation);
        return conversation;
    }

    @Override
    public Optional<Conversation> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<Conversation> findByParticipants(String userA, String userB) {
        return store.values().stream()
                .filter(c -> (c.participantA().equals(userA) && c.participantB().equals(userB))
                          || (c.participantA().equals(userB) && c.participantB().equals(userA)))
                .findFirst();
    }
}
