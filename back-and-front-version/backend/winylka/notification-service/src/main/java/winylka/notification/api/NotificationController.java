package winylka.notification.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import winylka.notification.dto.OrderShippedRequest;
import winylka.notification.service.OrderNotificationService;
import winylka.notification.dto.ProductRestockedRequest;
import winylka.notification.service.StockNotificationService;


@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final OrderNotificationService notificationService;
    private final StockNotificationService stockNotificationService;

    public NotificationController(OrderNotificationService notificationService, StockNotificationService stockNotificationService) {
        this.notificationService = notificationService;
        this.stockNotificationService = stockNotificationService;
    }

    @PostMapping("/order-shipped")
    public ResponseEntity<Void> orderShipped(@RequestBody OrderShippedRequest request) {
        notificationService.notifyOrderShipped(
                request.orderId(),
                request.customerFullName(),
                request.customerEmail(),
                request.trackingNumber()
        );

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/product-restocked")
    public ResponseEntity<Void> productRestocked(@RequestBody ProductRestockedRequest request) {
        stockNotificationService.notifyProductRestocked(
                request.productId(),
                request.email(),
                request.type()
        );

        return ResponseEntity.noContent().build();
    }
}