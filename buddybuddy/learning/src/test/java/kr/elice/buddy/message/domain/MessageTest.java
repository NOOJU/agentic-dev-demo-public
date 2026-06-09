package kr.elice.buddy.message.domain;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class MessageTest {

    @Test
    void messageHasTimestamp() {
        Message msg = new Message("conv-1", "user-a", "안녕");
        assertThat(msg.sentAt()).isNotNull();
        assertThat(msg.content()).isEqualTo("안녕");
        assertThat(msg.senderId()).isEqualTo("user-a");
    }

    @Test
    void messagesHaveUniqueIds() {
        Message a = new Message("conv-1", "user-a", "hi");
        Message b = new Message("conv-1", "user-a", "hi");
        assertThat(a.id()).isNotEqualTo(b.id());
    }
}
