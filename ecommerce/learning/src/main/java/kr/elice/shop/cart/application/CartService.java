package kr.elice.shop.cart.application;

import java.util.concurrent.atomic.AtomicLong;
import kr.elice.shop.catalog.application.CatalogService;
import kr.elice.shop.catalog.domain.Product;
import kr.elice.shop.catalog.domain.ProductStatus;
import kr.elice.shop.cart.domain.Cart;
import kr.elice.shop.cart.domain.CartRepository;
import kr.elice.shop.shared.DomainException;
import kr.elice.shop.shared.ErrorCode;
import org.springframework.stereotype.Service;

/**
 * 장바구니 응용 서비스입니다. 담기·수량변경·삭제·비우기를 조율하고,
 * ARCHIVED 상품 담기를 차단합니다.
 */
@Service
public class CartService {

    private final CartRepository carts;
    private final CatalogService catalog;
    private final AtomicLong sequence = new AtomicLong();

    public CartService(CartRepository carts, CatalogService catalog) {
        this.carts = carts;
        this.catalog = catalog;
    }

    public Cart create() {
        Cart cart = new Cart("cart_" + sequence.incrementAndGet());
        return carts.save(cart);
    }

    public Cart get(String cartId) {
        return carts.findById(cartId)
                .orElseThrow(() -> new DomainException(ErrorCode.NOT_FOUND, "장바구니를 찾을 수 없습니다: " + cartId));
    }

    public Cart addItem(String cartId, String productId, int quantity) {
        Cart cart = get(cartId);
        Product product = catalog.get(productId);
        if (product.status() == ProductStatus.ARCHIVED) {
            throw new DomainException(ErrorCode.PRODUCT_ARCHIVED, "아카이브된 상품은 담을 수 없습니다");
        }
        cart.addItem(productId, quantity);
        return carts.save(cart);
    }

    public Cart updateQuantity(String cartId, String productId, int quantity) {
        Cart cart = get(cartId);
        cart.updateQuantity(productId, quantity);
        return carts.save(cart);
    }

    public Cart removeItem(String cartId, String productId) {
        Cart cart = get(cartId);
        cart.removeItem(productId);
        return carts.save(cart);
    }

    public Cart clear(String cartId) {
        Cart cart = get(cartId);
        cart.clear();
        return carts.save(cart);
    }
}
