package kr.elice.shop.inventory.web;

import java.util.LinkedHashMap;
import java.util.Map;
import kr.elice.shop.catalog.application.CatalogService;
import kr.elice.shop.inventory.application.InventoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 재고 가용분 조회 REST 표면입니다. */
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventory;
    private final CatalogService catalog;

    public InventoryController(InventoryService inventory, CatalogService catalog) {
        this.inventory = inventory;
        this.catalog = catalog;
    }

    @GetMapping("/{productId}")
    public Map<String, Object> available(@PathVariable String productId) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("productId", productId);
        body.put("available", inventory.available(productId));
        body.put("stockQuantity", catalog.get(productId).stockQuantity());
        return body;
    }
}
