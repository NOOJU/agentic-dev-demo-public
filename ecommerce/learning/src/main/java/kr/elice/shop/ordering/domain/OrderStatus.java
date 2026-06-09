package kr.elice.shop.ordering.domain;

/** 주문 상태입니다. CREATED → PAID → FULFILLED 로 한 방향 전환하며, CANCELLED 로 종료될 수 있습니다. */
public enum OrderStatus {
    CREATED,
    PAID,
    FULFILLED,
    CANCELLED
}
