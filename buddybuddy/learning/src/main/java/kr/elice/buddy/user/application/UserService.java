package kr.elice.buddy.user.application;

import kr.elice.buddy.user.domain.User;
import kr.elice.buddy.user.domain.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** 닉네임으로 등록. 이미 존재하면 기존 사용자를 반환한다 (AC-U1, AC-U3). */
    public User register(String nickname) {
        return userRepository.findByNickname(nickname)
                .orElseGet(() -> userRepository.save(new User(nickname)));
    }

    /** 전체 사용자 목록 반환 (AC-U2). */
    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User findById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new kr.elice.buddy.shared.DomainException(
                        kr.elice.buddy.shared.ErrorCode.NOT_FOUND, "user not found: " + id));
    }
}
