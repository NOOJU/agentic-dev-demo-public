package kr.elice.buddy.conversation.web;

import kr.elice.buddy.conversation.application.ConversationService;
import kr.elice.buddy.conversation.domain.Conversation;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> start(@RequestBody Map<String, String> body) {
        Conversation c = conversationService.start(body.get("userAId"), body.get("userBId"));
        return toView(c);
    }

    @GetMapping("/{id}")
    public Map<String, Object> get(@PathVariable String id) {
        return toView(conversationService.findById(id));
    }

    private Map<String, Object> toView(Conversation c) {
        return Map.of("id", c.id(), "participantA", c.participantA(), "participantB", c.participantB());
    }
}
