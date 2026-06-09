package kr.elice.buddy.user.domain;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(String id);
    Optional<User> findByNickname(String nickname);
    List<User> findAll();
}
