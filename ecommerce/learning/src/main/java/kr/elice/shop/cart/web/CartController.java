package kr.elice.shop.cart.web;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import kr.elice.shop.cart.application.CartService;
import kr.elice.shop.cart.domain.Cart;
import kr.elice.shop.catalog.application.CatalogService;
import kr.elice.shop.catalog.domain.Product;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 장바구니 REST 표면입니다. 조회·담기·수량변경·삭제·비우기를 노출합니다. */
@RestController
@RequestMapping("/api/carts")
public class CartController {

    private final CartService carts;
    private final CatalogService catalog;

    public CartController(CartService carts, CatalogService catalog) {
        this.carts = carts;
        this.catalog = catalog;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> create() {
        Cart cart = carts.create();
        return Map.of("cartId", cart.id());
    }

    @GetMapping("/{id}")
    public CartView get(@PathVariable String id) {
        return view(carts.get(id));
    }

    @PostMapping("/{id}/items")
    public CartView addItem(@PathVariable String id, @RequestBody ItemRequest request) {
        return view(carts.addItem(id, request.productId(), request.qty()));
    }

    @PatchMapping("/{id}/items/{productId}")
    public CartView updateQuantity(
            @PathVariable String id, @PathVariable String productId, @RequestBody QuantityRequest request) {
        return view(carts.updateQuantity(id, productId, request.qty()));
    }

    @DeleteMapping("/{id}/items/{productId}")
    public CartView removeItem(@PathVariable String id, @PathVariable String productId) {
        return view(carts.removeItem(id, productId));
    }

    @PostMapping("/{id}/clear")
    public CartView clear(@PathVariable String id) {
        return view(carts.clear(id));
    }

    /** 장바구니의 현재 항목에 카탈로그 가격을 입혀 총액과 함께 뷰로 만듭니다. */
    private CartView view(Cart cart) {
        List<CartView.Item> items = new ArrayList<>();
        long total = 0;
        for (Map.Entry<String, Integer> entry : cart.items().entrySet()) {
            Product product = catalog.get(entry.getKey());
            int qty = entry.getValue();
            long subtotal = product.price().amount() * qty;
            items.add(new CartView.Item(product.id(), product.name(), product.price().amount(), qty, subtotal));
            total += subtotal;
        }
        return new CartView(cart.id(), items, total);
    }

    public record ItemRequest(String productId, int qty) {}

    public record QuantityRequest(int qty) {}
}
