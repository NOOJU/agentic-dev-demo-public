package kr.elice.shop.inventory.domain;

import kr.elice.shop.shared.DomainException;
import kr.elice.shop.shared.ErrorCode;

/**
 * 재고 예약 애그리거트입니다. 예약은 가용분을 점유하지만 물리 재고는 건드리지 않습니다.
 * 확정되면 물리 재고가 실제 차감되고, 해제되면 점유가 풀립니다.
 */
public class Reservation {

    private final String id;
    private final String productId;
    private final int quantity;
    private ReservationStatus status;

    public Reservation(String id, String productId, int quantity) {
        this.id = id;
        this.productId = productId;
        this.quantity = quantity;
        this.status = ReservationStatus.RESERVED;
    }

    public void confirm() {
        if (status != ReservationStatus.RESERVED) {
            throw new DomainException(ErrorCode.INVALID_STATE_TRANSITION, "예약(RESERVED) 상태만 확정할 수 있습니다");
        }
        this.status = ReservationStatus.CONFIRMED;
    }

    public void release() {
        this.status = ReservationStatus.RELEASED;
    }

    /** 가용분을 점유 중인(RESERVED) 예약만 가용 재고 계산에 반영됩니다. */
    public boolean holdsAvailability() {
        return status == ReservationStatus.RESERVED;
    }

    public String id() {
        return id;
    }

    public String productId() {
        return productId;
    }

    public int quantity() {
        return quantity;
    }

    public ReservationStatus status() {
        return status;
    }
}
