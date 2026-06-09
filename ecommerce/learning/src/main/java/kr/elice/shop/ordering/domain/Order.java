package kr.elice.shop.ordering.domain;

import java.util.ArrayList;
import java.util.List;
import kr.elice.shop.shared.DomainException;
import kr.elice.shop.shared.ErrorCode;
import kr.elice.shop.shared.Money;

/**
 * 주문 애그리거트이자 상태머신입니다. 총액이 0원 이하면 생성을 거부하고,
 * CREATED → PAID → FULFILLED 의 정방향 전환만 허용합니다. FULFILLED 주문은 취소할 수 없습니다.
 */
public class Order {

    private final String id;
    private final List<OrderLine> lines;
    private final List<String> reservationIds;
    private final Money totalAmount;
    private OrderStatus status;
    private String paymentId;

    private Order(String id, List<OrderLine> lines, List<String> reservationIds, Money totalAmount) {
        this.id = id;
        this.lines = lines;
        this.reservationIds = reservationIds;
        this.totalAmount = totalAmount;
        this.status = OrderStatus.CREATED;
    }

    public static Order create(String id, List<OrderLine> lines, List<String> reservationIds) {
        Money total = Money.ZERO;
        for (OrderLine line : lines) {
            total = total.plus(line.subtotal());
        }
        if (total.isNotPositive()) {
            throw new DomainException(ErrorCode.INVALID_AMOUNT, "주문 총액은 0원보다 커야 합니다");
        }
        return new Order(id, new ArrayList<>(lines), new ArrayList<>(reservationIds), total);
    }

    public void markPaid(String paymentId) {
        if (status != OrderStatus.CREATED) {
            throw new DomainException(ErrorCode.INVALID_STATE_TRANSITION, "결제할 수 있는 상태가 아닙니다");
        }
        this.status = OrderStatus.PAID;
        this.paymentId = paymentId;
    }

    public void fulfill() {
        if (status == OrderStatus.CREATED) {
            throw new DomainException(ErrorCode.PAYMENT_REQUIRED, "결제 후에만 이행할 수 있습니다");
        }
        if (status != OrderStatus.PAID) {
            throw new DomainException(ErrorCode.INVALID_STATE_TRANSITION, "이행할 수 있는 상태가 아닙니다");
        }
        this.status = OrderStatus.FULFILLED;
    }

    /**
     * 주문을 취소합니다. CREATED·PAID 에서만 가능합니다.
     *
     * @return 결제된 주문을 취소한 경우 true (환불이 필요하다는 신호)
     */
    public boolean cancel() {
        if (status == OrderStatus.FULFILLED || status == OrderStatus.CANCELLED) {
            throw new DomainException(ErrorCode.INVALID_STATE_TRANSITION, "취소할 수 있는 상태가 아닙니다");
        }
        boolean refundRequired = status == OrderStatus.PAID;
        this.status = OrderStatus.CANCELLED;
        return refundRequired;
    }

    public String id() {
        return id;
    }

    public List<OrderLine> lines() {
        return List.copyOf(lines);
    }

    public List<String> reservationIds() {
        return List.copyOf(reservationIds);
    }

    public Money totalAmount() {
        return totalAmount;
    }

    public OrderStatus status() {
        return status;
    }

    public String paymentId() {
        return paymentId;
    }
}
