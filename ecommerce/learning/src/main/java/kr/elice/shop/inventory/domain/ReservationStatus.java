package kr.elice.shop.inventory.domain;

/** 예약 상태입니다. RESERVED(가용분 점유) → CONFIRMED(물리 차감) 또는 RELEASED(해제). */
public enum ReservationStatus {
    RESERVED,
    CONFIRMED,
    RELEASED
}
