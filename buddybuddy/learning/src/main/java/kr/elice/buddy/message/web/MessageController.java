package kr.elice.buddy.message.web;

import kr.elice.buddy.message.application.MessageService;
import kr.elice.buddy.message.domain.Message;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/conversations/{conversationId}/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> send(@PathVariable String conversationId,
                                    @RequestBody Map<String, String> body) {
        Message msg = messageService.send(conversationId, body.get("senderId"), body.get("content"));
        return toView(msg);
    }

    @GetMapping
    public List<Map<String, Object>> list(@PathVariable String conversationId,
                                          @RequestParam(required = false) String since) {
        return messageService.findMessages(conversationId, since).stream().map(this::toView).toList();
    }

    private Map<String, Object> toView(Message m) {
        return Map.of(
                "id", m.id(),
                "conversationId", m.conversationId(),
                "senderId", m.senderId(),
                "content", m.content(),
                "sentAt", m.sentAt().toString()
        );
    }
}
