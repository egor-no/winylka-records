package winylka.catalog.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import winylka.catalog.dto.StockSubscriptionRequest;
import winylka.catalog.dto.StockSubscriptionResponse;
import winylka.catalog.service.StockSubscriptionService;

@RestController
@RequestMapping("/api/products")
@CrossOrigin
public class StockSubscriptionController {

    private final StockSubscriptionService subscriptionService;

    public StockSubscriptionController(StockSubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping("/{productId}/stock-subscriptions")
    public ResponseEntity<StockSubscriptionResponse> subscribe(
            @PathVariable int productId,
            @RequestBody StockSubscriptionRequest request
    ) {
        StockSubscriptionResponse response =
                subscriptionService.subscribe(
                        productId,
                        request.getEmail(),
                        request.getType()
                );

        return ResponseEntity.ok(response);
    }
}