package kr.elice.shop.cart.domain;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 장바구니 애그리거트입니다. 같은 상품을 다시 담으면 수량이 합쳐지고,
 * 수량을 0으로 바꾸면 항목이 제거됩니다. 담는 순서를 보존합니다.
 */
public class Cart {

    private final String id;
    private final Map<String, Integer> items = new LinkedHashMap<>();

    public Cart(String id) {
        this.id = id;
    }

    public void addItem(String productId, int quantity) {
        if (quantity <= 0) {
            return;
        }
        items.merge(productId, quantity, Integer::sum);
    }

    public void updateQuantity(String productId, int quantity) {
        if (quantity <= 0) {
            items.remove(productId);
        } else {
            items.put(productId, quantity);
        }
    }

    public void removeItem(String productId) {
        items.remove(productId);
    }

    public void clear() {
        items.clear();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public String id() {
        return id;
    }

    /** productId → quantity 의 방어 복사본입니다. */
    public Map<String, Integer> items() {
        return new LinkedHashMap<>(items);
    }
}
