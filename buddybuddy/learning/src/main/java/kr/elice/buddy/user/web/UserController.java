package kr.elice.buddy.user.web;

import kr.elice.buddy.user.application.UserService;
import kr.elice.buddy.user.domain.User;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> register(@RequestBody Map<String, String> body) {
        User user = userService.register(body.get("nickname"));
        return toView(user);
    }

    @GetMapping
    public List<Map<String, Object>> list() {
        return userService.findAll().stream().map(this::toView).toList();
    }

    private Map<String, Object> toView(User u) {
        return Map.of("id", u.id(), "nickname", u.nickname(), "status", u.status().name());
    }
}
