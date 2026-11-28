package winylka.dto;

public record ProductRestockedRequest(
        int productId,
        String email,
        String type
) {
}