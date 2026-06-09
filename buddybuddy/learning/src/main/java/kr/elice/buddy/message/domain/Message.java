package kr.elice.buddy.message.domain;

import java.time.Instant;
import java.util.UUID;

public class Message {

    private final String id;
    private final String conversationId;
    private final String senderId;
    private final String content;
    private final Instant sentAt;

    public Message(String conversationId, String senderId, String content) {
        this.id = UUID.randomUUID().toString();
        this.conversationId = conversationId;
        this.senderId = senderId;
        this.content = content;
        this.sentAt = Instant.now();
    }

    public String id() { return id; }
    public String conversationId() { return conversationId; }
    public String senderId() { return senderId; }
    public String content() { return content; }
    public Instant sentAt() { return sentAt; }
}
