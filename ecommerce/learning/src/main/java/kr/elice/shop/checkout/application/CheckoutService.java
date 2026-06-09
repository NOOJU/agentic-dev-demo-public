package kr.elice.shop.checkout.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import kr.elice.shop.cart.application.CartService;
import kr.elice.shop.cart.domain.Cart;
import kr.elice.shop.catalog.application.CatalogService;
import kr.elice.shop.catalog.domain.Product;
import kr.elice.shop.inventory.application.InventoryService;
import kr.elice.shop.inventory.domain.Reservation;
import kr.elice.shop.ordering.application.OrderService;
import kr.elice.shop.ordering.domain.Order;
import kr.elice.shop.ordering.domain.OrderLine;
import kr.elice.shop.payment.application.PaymentService;
import kr.elice.shop.shared.DomainException;
import kr.elice.shop.shared.ErrorCode;
import org.springframework.stereotype.Service;

/**
 * 체크아웃 오케스트레이션입니다. 장바구니 → 예약 → 주문 흐름을 묶고,
 * 한 줄이라도 실패하면 이미 잡은 예약을 모두 풀어 부분 예약을 남기지 않습니다.
 * 취소 시에는 예약을 해제하고, 결제된 주문이면 환불까지 보상합니다.
 */
@Service
public class CheckoutService {

    private final CartService carts;
    private final CatalogService catalog;
    private final InventoryService inventory;
    private final OrderService orders;
    private final PaymentService payments;
    private final Map<String, String> idempotencyKeys = new ConcurrentHashMap<>();

    public CheckoutService(
            CartService carts,
            CatalogService catalog,
            InventoryService inventory,
            OrderService orders,
            PaymentService payments) {
        this.carts = carts;
        this.catalog = catalog;
        this.inventory = inventory;
        this.orders = orders;
        this.payments = payments;
    }

    /** 장바구니를 주문으로 전환합니다. 동일 멱등 키 재요청은 기존 주문을 반환합니다. */
    public Order checkout(String cartId, String idempotencyKey) {
        if (idempotencyKey != null) {
            String existingOrderId = idempotencyKeys.get(idempotencyKey);
            if (existingOrderId != null) {
                return orders.get(existingOrderId);
            }
        }

        Cart cart = carts.get(cartId);
        if (cart.isEmpty()) {
            throw new DomainException(ErrorCode.EMPTY_CART, "빈 장바구니는 체크아웃할 수 없습니다");
        }

        List<OrderLine> lines = new ArrayList<>();
        List<String> reservationIds = new ArrayList<>();
        try {
            for (Map.Entry<String, Integer> entry : cart.items().entrySet()) {
                String productId = entry.getKey();
                int quantity = entry.getValue();
                Reservation reservation = inventory.reserve(productId, quantity);
                reservationIds.add(reservation.id());
                Product product = catalog.get(productId);
                lines.add(new OrderLine(product.id(), product.name(), product.price(), quantity));
            }
        } catch (DomainException ex) {
            // 보상: 이미 잡은 예약을 모두 해제해 부분 예약을 남기지 않습니다.
            for (String reservationId : reservationIds) {
                inventory.release(reservationId);
            }
            throw ex;
        }

        Order order = Order.create(orders.nextId(), lines, reservationIds);
        orders.save(order);
        if (idempotencyKey != null) {
            idempotencyKeys.put(idempotencyKey, order.id());
        }
        return order;
    }

    /** 주문을 취소하고 예약을 해제합니다. 결제된 주문이면 환불까지 보상합니다. */
    public Order cancel(String orderId) {
        Order order = orders.get(orderId);
        boolean refundRequired = order.cancel();
        for (String reservationId : order.reservationIds()) {
            inventory.release(reservationId);
        }
        if (refundRequired) {
            payments.refundByOrder(orderId);
        }
        orders.save(order);
        return order;
    }
}
