package kr.elice.shop.ordering.domain;

import java.util.List;
import java.util.Optional;

/** 주문 저장소 포트입니다. */
public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(String id);

    List<Order> findAll();
}
