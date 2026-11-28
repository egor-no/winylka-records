package winylka.notification.dto;

public record ProductRestockedRequest(
        int productId,
        String email,
        String type
) {
}