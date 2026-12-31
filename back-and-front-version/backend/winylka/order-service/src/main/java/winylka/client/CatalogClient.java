package winylka.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import winylka.dto.ProductDTO;

import java.util.Collection;
import java.util.Map;

@Component
public class CatalogClient {

    private final RestClient restClient;

    public CatalogClient(
            RestClient.Builder builder,
            @Value("${app.catalog-service.url}") String url
    ) {
        this.restClient = builder.baseUrl(url).build();
    }

    public ProductDTO findById(int id) {
        try {
            return restClient.get()
                    .uri("/api/products/{id}", id)
                    .retrieve()
                    .body(ProductDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }

    public Map<Integer, ProductDTO> mapByIds(Collection<Integer> ids) {
        return restClient.post()
                .uri("/api/internal/products/batch")
                .body(ids)
                .retrieve()
                .body(new ParameterizedTypeReference<
                        Map<Integer, ProductDTO>>() {});
    }

    public String reserve(Map<Integer, Integer> requestedAmounts) {
        ReservationResponse response = restClient.post()
                .uri("/api/internal/reservations")
                .body(requestedAmounts)
                .retrieve()
                .body(ReservationResponse.class);

        if (response == null || response.reservationKey() == null) {
            throw new IllegalStateException("Empty reservation response");
        }

        return response.reservationKey();
    }

    public void confirm(String reservationKey, long orderId) {
        restClient.post()
                .uri("/api/internal/reservations/{key}/confirm",
                        reservationKey)
                .body(new ConfirmRequest(orderId))
                .retrieve()
                .toBodilessEntity();
    }

    public void cancel(String reservationKey) {
        restClient.post()
                .uri("/api/internal/reservations/{key}/cancel",
                        reservationKey)
                .retrieve()
                .toBodilessEntity();
    }

    public ReservationState getReservationState(String reservationKey) {
        return restClient.get()
                .uri("/api/internal/reservations/{key}", reservationKey)
                .retrieve()
                .body(ReservationState.class);
    }

    public record ReservationResponse(String reservationKey) {}

    public record ReservationState(String status, Long orderId) {}

    public record ConfirmRequest(long orderId) {}
}