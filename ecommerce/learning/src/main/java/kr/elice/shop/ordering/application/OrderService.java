package kr.elice.shop.ordering.application;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import kr.elice.shop.ordering.domain.Order;
import kr.elice.shop.ordering.domain.OrderRepository;
import kr.elice.shop.ordering.domain.OrderStatus;
import kr.elice.shop.shared.DomainException;
import kr.elice.shop.shared.ErrorCode;
import kr.elice.shop.shared.Page;
import org.springframework.stereotype.Service;

/**
 * 주문 응용 서비스입니다. 주문 ID 발급·저장·조회·목록과 상태 전환(이행·결제완료)을
 * 담당합니다. 취소 보상(예약 해제 + 환불)은 흐름을 아는 checkout 이 조율합니다.
 */
@Service
public class OrderService {

    private final OrderRepository orders;
    private final AtomicLong sequence = new AtomicLong();

    public OrderService(OrderRepository orders) {
        this.orders = orders;
    }

    public String nextId() {
        return "ord_" + sequence.incrementAndGet();
    }

    public Order save(Order order) {
        return orders.save(order);
    }

    public Order get(String id) {
        return orders.findById(id)
                .orElseThrow(() -> new DomainException(ErrorCode.NOT_FOUND, "주문을 찾을 수 없습니다: " + id));
    }

    public Order markPaid(String id, String paymentId) {
        Order order = get(id);
        order.markPaid(paymentId);
        return orders.save(order);
    }

    public Order fulfill(String id) {
        Order order = get(id);
        order.fulfill();
        return orders.save(order);
    }

    public Page<Order> search(OrderStatus status, int page, int size) {
        List<Order> matched = orders.findAll().stream()
                .filter(o -> status == null || o.status() == status)
                .sorted(Comparator.comparing(Order::id))
                .toList();
        return Page.of(matched, page, size);
    }
}
