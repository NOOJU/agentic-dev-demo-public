package kr.elice.buddy.message.application;

import kr.elice.buddy.conversation.application.ConversationService;
import kr.elice.buddy.conversation.domain.Conversation;
import kr.elice.buddy.message.domain.Message;
import kr.elice.buddy.message.domain.MessageRepository;
import kr.elice.buddy.shared.DomainException;
import kr.elice.buddy.shared.ErrorCode;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final ConversationService conversationService;

    public MessageService(MessageRepository messageRepository, ConversationService conversationService) {
        this.messageRepository = messageRepository;
        this.conversationService = conversationService;
    }

    /** 메시지 전송. 비참여자는 거부한다 (AC-M1, AC-M4). */
    public Message send(String conversationId, String senderId, String content) {
        Conversation conv = conversationService.findById(conversationId);
        if (!conv.hasParticipant(senderId)) {
            throw new DomainException(ErrorCode.NOT_PARTICIPANT, "user not in conversation: " + senderId);
        }
        return messageRepository.save(new Message(conversationId, senderId, content));
    }

    /** 전체 메시지 조회 (AC-M2). since 가 있으면 그 이후만 반환 (AC-M3). */
    public List<Message> findMessages(String conversationId, String sinceId) {
        List<Message> all = messageRepository.findByConversationId(conversationId);
        if (sinceId == null || sinceId.isBlank()) return all;
        int idx = -1;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).id().equals(sinceId)) { idx = i; break; }
        }
        return idx >= 0 ? all.subList(idx + 1, all.size()) : all;
    }
}
