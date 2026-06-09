package kr.elice.shop.shared;

/**
 * 비즈니스 규칙 위반을 나타내는 도메인 예외입니다. 항상 {@link ErrorCode} 를 가지며,
 * 그 코드가 HTTP 상태와 응답 코드 문자열을 결정합니다.
 */
public class DomainException extends RuntimeException {

    private final ErrorCode code;

    public DomainException(ErrorCode code) {
        super(code.name());
        this.code = code;
    }

    public DomainException(ErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public ErrorCode code() {
        return code;
    }
}
