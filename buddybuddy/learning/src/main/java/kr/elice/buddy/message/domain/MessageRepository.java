package kr.elice.buddy.message.domain;

import java.util.List;

public interface MessageRepository {
    Message save(Message message);
    List<Message> findByConversationId(String conversationId);
}
