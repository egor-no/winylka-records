package winylka.notification.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import winylka.notification.dto.OrderShippedRequest;
import winylka.notification.service.OrderNotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final OrderNotificationService notificationService;

    public NotificationController(OrderNotificationService notificationService) {
        this.notificationService = notificationService;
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
}