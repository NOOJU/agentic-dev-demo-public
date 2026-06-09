package kr.elice.buddy.user.domain;

import java.util.UUID;

public class User {

    private final String id;
    private final String nickname;
    private UserStatus status;

    public User(String nickname) {
        this.id = UUID.randomUUID().toString();
        this.nickname = nickname;
        this.status = UserStatus.ONLINE;
    }

    public String id() { return id; }
    public String nickname() { return nickname; }
    public UserStatus status() { return status; }
}
