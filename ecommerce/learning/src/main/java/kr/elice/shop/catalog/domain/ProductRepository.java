package kr.elice.shop.catalog.domain;

import java.util.List;
import java.util.Optional;

/** 상품 저장소 포트입니다. 인메모리·JPA 등 어댑터로 교체할 수 있습니다. */
public interface ProductRepository {

    Product save(Product product);

    Optional<Product> findById(String id);

    List<Product> findAll();
}
