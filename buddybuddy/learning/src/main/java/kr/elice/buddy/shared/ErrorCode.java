package kr.elice.buddy.shared;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    NOT_FOUND(HttpStatus.NOT_FOUND),
    NOT_PARTICIPANT(HttpStatus.FORBIDDEN),
    INVALID_STATE_TRANSITION(HttpStatus.CONFLICT);

    private final HttpStatus status;

    ErrorCode(HttpStatus status) { this.status = status; }

    public HttpStatus status() { return status; }
}
