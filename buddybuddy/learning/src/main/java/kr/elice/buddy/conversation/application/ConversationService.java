package kr.elice.buddy.conversation.application;

import kr.elice.buddy.conversation.domain.Conversation;
import kr.elice.buddy.conversation.domain.ConversationRepository;
import kr.elice.buddy.shared.DomainException;
import kr.elice.buddy.shared.ErrorCode;
import kr.elice.buddy.user.application.UserService;
import org.springframework.stereotype.Service;

@Service
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final UserService userService;

    public ConversationService(ConversationRepository conversationRepository, UserService userService) {
        this.conversationRepository = conversationRepository;
        this.userService = userService;
    }

    /** 두 사용자 간 대화 시작. 이미 존재하면 기존 대화방 반환 (AC-V1, AC-V2, AC-V3). */
    public Conversation start(String userAId, String userBId) {
        userService.findById(userAId);  // AC-V3: NOT_FOUND 검증
        userService.findById(userBId);
        return conversationRepository.findByParticipants(userAId, userBId)
                .orElseGet(() -> conversationRepository.save(new Conversation(userAId, userBId)));
    }

    public Conversation findById(String id) {
        return conversationRepository.findById(id)
                .orElseThrow(() -> new DomainException(ErrorCode.NOT_FOUND, "conversation not found: " + id));
    }
}
