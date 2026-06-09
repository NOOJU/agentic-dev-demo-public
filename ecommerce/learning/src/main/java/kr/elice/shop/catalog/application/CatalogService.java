package kr.elice.shop.catalog.application;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import kr.elice.shop.catalog.domain.Product;
import kr.elice.shop.catalog.domain.ProductRepository;
import kr.elice.shop.catalog.domain.ProductStatus;
import kr.elice.shop.shared.DomainException;
import kr.elice.shop.shared.ErrorCode;
import kr.elice.shop.shared.Money;
import kr.elice.shop.shared.Page;
import org.springframework.stereotype.Service;

/**
 * 상품 카탈로그 응용 서비스입니다. 등록(멱등)·단건 조회·검색/페이징·재고가감·아카이브를
 * 조율합니다. 비즈니스 규칙은 {@link Product} 애그리거트가 보유하고, 서비스는 흐름과
 * 저장소 연결만 담당합니다.
 */
@Service
public class CatalogService {

    private final ProductRepository products;
    private final AtomicLong sequence = new AtomicLong();
    private final Map<String, String> idempotencyKeys = new ConcurrentHashMap<>();

    public CatalogService(ProductRepository products) {
        this.products = products;
    }

    /** 상품을 등록합니다. 동일 멱등 키 재요청 시 기존 상품을 반환합니다. */
    public Product create(String name, long price, int initialStock, String idempotencyKey) {
        if (idempotencyKey != null) {
            String existingId = idempotencyKeys.get(idempotencyKey);
            if (existingId != null) {
                return get(existingId);
            }
        }
        String id = "prod_" + sequence.incrementAndGet();
        Product product = Product.create(id, name, Money.won(price), initialStock);
        products.save(product);
        if (idempotencyKey != null) {
            idempotencyKeys.put(idempotencyKey, id);
        }
        return product;
    }

    public Product get(String id) {
        return products.findById(id)
                .orElseThrow(() -> new DomainException(ErrorCode.NOT_FOUND, "상품을 찾을 수 없습니다: " + id));
    }

    public Product addStock(String id, int quantity) {
        Product product = get(id);
        product.addStock(quantity);
        return products.save(product);
    }

    public Product reduceStock(String id, int quantity) {
        Product product = get(id);
        product.reduceStock(quantity);
        return products.save(product);
    }

    public Product archive(String id) {
        Product product = get(id);
        product.archive();
        return products.save(product);
    }

    /** 이름 검색·상태 필터·페이징을 적용한 목록입니다. */
    public Page<Product> search(String query, ProductStatus status, int page, int size) {
        List<Product> matched = products.findAll().stream()
                .filter(p -> query == null || query.isBlank() || p.name().contains(query))
                .filter(p -> status == null || p.status() == status)
                .sorted(Comparator.comparing(Product::id))
                .toList();
        return Page.of(matched, page, size);
    }
}
