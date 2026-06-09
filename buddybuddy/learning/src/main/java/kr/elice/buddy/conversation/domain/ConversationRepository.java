package kr.elice.buddy.conversation.domain;

import java.util.Optional;

public interface ConversationRepository {
    Conversation save(Conversation conversation);
    Optional<Conversation> findById(String id);
    Optional<Conversation> findByParticipants(String userA, String userB);
}
