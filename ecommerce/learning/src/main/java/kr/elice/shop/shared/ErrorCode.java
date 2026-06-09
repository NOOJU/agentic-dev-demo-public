package kr.elice.shop.shared;

import org.springframework.http.HttpStatus;

/**
 * 도메인 오류 코드와 HTTP 상태의 단일 매핑표입니다.
 * 비즈니스 규칙 위반은 모두 이 코드 중 하나로 표현되고,
 * {@link ApiExceptionHandler} 가 여기 매핑된 상태로 응답합니다.
 */
public enum ErrorCode {

    INVALID_PRICE(HttpStatus.BAD_REQUEST),
    INVALID_AMOUNT(HttpStatus.BAD_REQUEST),
    INVALID_QUANTITY(HttpStatus.BAD_REQUEST),
    EMPTY_CART(HttpStatus.BAD_REQUEST),
    INSUFFICIENT_STOCK(HttpStatus.CONFLICT),
    PRODUCT_ARCHIVED(HttpStatus.CONFLICT),
    PAYMENT_REQUIRED(HttpStatus.CONFLICT),
    INVALID_STATE_TRANSITION(HttpStatus.CONFLICT),
    ALREADY_PAID(HttpStatus.CONFLICT),
    REFUND_NOT_ALLOWED(HttpStatus.CONFLICT),
    PAYMENT_DECLINED(HttpStatus.PAYMENT_REQUIRED),
    NOT_FOUND(HttpStatus.NOT_FOUND);

    private final HttpStatus status;

    ErrorCode(HttpStatus status) {
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }
}
