package winylka.catalog.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import winylka.catalog.service.StockReservationService;

import java.util.Map;

@RestController
@RequestMapping("/api/internal/reservations")
public class InternalStockReservationController {

    private final StockReservationService reservationService;

    public InternalStockReservationController(StockReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ReservationResponse reserve(@RequestBody Map<Integer, Integer> requestedAmounts) {
        String key = reservationService.reserve(requestedAmounts);

        return new ReservationResponse(key);
    }

    @PostMapping("/{key}/confirm")
    public ResponseEntity<Void> confirm(
            @PathVariable String key,
            @RequestBody ConfirmRequest request
    ) {
        reservationService.confirm(key, request.orderId());

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{key}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable String key) {
        reservationService.cancel(key);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{key}")
    public StockReservationService.ReservationState getState(@PathVariable String key) {
        return reservationService.getState(key);
    }

    public record ReservationResponse(String reservationKey) {}

    public record ConfirmRequest(long orderId) {}
}