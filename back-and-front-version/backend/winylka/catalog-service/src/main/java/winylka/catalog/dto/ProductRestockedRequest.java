package winylka.catalog.dto;

public record ProductRestockedRequest(
        int productId,
        String email,
        String type
) {
}