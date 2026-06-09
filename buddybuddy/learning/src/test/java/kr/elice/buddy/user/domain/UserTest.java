package kr.elice.buddy.user.domain;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class UserTest {

    @Test
    void newUserIsOnline() {
        User user = new User("현주");
        assertThat(user.status()).isEqualTo(UserStatus.ONLINE);
        assertThat(user.nickname()).isEqualTo("현주");
        assertThat(user.id()).isNotBlank();
    }

    @Test
    void twoUsersHaveDifferentIds() {
        User a = new User("현주");
        User b = new User("현주");
        assertThat(a.id()).isNotEqualTo(b.id());
    }
}
