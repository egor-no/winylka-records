package winylka.catalog.api;

import org.springframework.web.bind.annotation.*;
import winylka.catalog.model.Product;
import winylka.catalog.service.ProductService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/internal/products")
public class InternalProductController {

    private final ProductService productService;

    public InternalProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping("/batch")
    public Map<Integer, Product> findByIds(@RequestBody List<Integer> ids) {
        return productService.mapByIds(ids);
    }
}