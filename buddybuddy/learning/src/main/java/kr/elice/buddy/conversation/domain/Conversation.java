package kr.elice.buddy.conversation.domain;

import java.util.UUID;

public class Conversation {

    private final String id;
    private final String participantA;
    private final String participantB;

    public Conversation(String participantA, String participantB) {
        this.id = UUID.randomUUID().toString();
        this.participantA = participantA;
        this.participantB = participantB;
    }

    public String id() { return id; }
    public String participantA() { return participantA; }
    public String participantB() { return participantB; }

    public boolean hasParticipant(String userId) {
        return participantA.equals(userId) || participantB.equals(userId);
    }
}
