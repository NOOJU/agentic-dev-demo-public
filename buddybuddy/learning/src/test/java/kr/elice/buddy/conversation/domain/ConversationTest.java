package kr.elice.buddy.conversation.domain;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class ConversationTest {

    @Test
    void participantsAreRecognized() {
        Conversation c = new Conversation("user-a", "user-b");
        assertThat(c.hasParticipant("user-a")).isTrue();
        assertThat(c.hasParticipant("user-b")).isTrue();
        assertThat(c.hasParticipant("user-c")).isFalse();
    }

    @Test
    void idIsAssigned() {
        Conversation c = new Conversation("a", "b");
        assertThat(c.id()).isNotBlank();
    }
}
