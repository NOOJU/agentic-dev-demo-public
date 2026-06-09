package kr.elice.shop.shared;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 전역 예외 핸들러입니다. 도메인 예외를 {@code {"code": ..., "message": ...}} JSON 과
 * 매핑된 HTTP 상태로 변환해 API 경계에서 일관되게 응답합니다.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<Map<String, Object>> handleDomain(DomainException ex) {
        return ResponseEntity
                .status(ex.code().status())
                .body(Map.of("code", ex.code().name(), "message", ex.getMessage()));
    }
}
