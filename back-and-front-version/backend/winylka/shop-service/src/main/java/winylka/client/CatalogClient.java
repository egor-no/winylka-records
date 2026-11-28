package winylka.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import winylka.model.Product;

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

    public Product findById(int id) {
        try {
            return restClient.get()
                    .uri("/api/products/{id}", id)
                    .retrieve()
                    .body(Product.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }

    public Map<Integer, Product> mapByIds(Collection<Integer> ids) {
        return restClient.post()
                .uri("/api/internal/products/batch")
                .body(ids)
                .retrieve()
                .body(new ParameterizedTypeReference<
                        Map<Integer, Product>>() {});
    }
}