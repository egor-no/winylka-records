package winylka;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import winylka.client.CatalogClient;
import winylka.dto.CartResponse;
import winylka.dto.ProductDTO;
import winylka.service.CartService;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CartServiceTest {

    private CatalogClient catalogClient;
    private CartService cartService;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        catalogClient = mock(CatalogClient.class);
        cartService = new CartService(catalogClient);
        session = new MockHttpSession();
    }

    @Test
    void shouldAddProductToCart() {
        ProductDTO product = createProduct(1, 5, 0);

        mockProduct(product);

        CartResponse response = cartService.add(session, 1, 2);

        assertEquals(1, response.getLines().size());
        assertEquals(2, response.getLines().get(0).getAmount());
        assertEquals(
                new BigDecimal("40.00"),
                response.getItemsTotal()
        );
    }

    @Test
    void shouldRejectAmountAboveAvailableStock() {
        ProductDTO product = createProduct(1, 5, 3);

        mockProduct(product);

        assertThrows(
                IllegalArgumentException.class,
                () -> cartService.add(session, 1, 3)
        );
    }

    @Test
    void shouldRemoveDeletedProductFromCart() {
        ProductDTO product = createProduct(1, 5, 0);

        mockProduct(product);

        cartService.add(session, 1, 2);

        when(catalogClient.mapByIds(anyCollection()))
                .thenReturn(Map.of());

        CartResponse response = cartService.getCart(session);

        assertTrue(response.getLines().isEmpty());
    }

    @Test
    void shouldReduceAmountWhenAvailableStockDecreases() {
        ProductDTO product = createProduct(1, 5, 0);

        mockProduct(product);

        cartService.add(session, 1, 4);

        product.setReservedQuantity(3);

        CartResponse response = cartService.getCart(session);

        assertEquals(1, response.getLines().size());
        assertEquals(2, response.getLines().get(0).getAmount());
        assertEquals(
                new BigDecimal("40.00"),
                response.getItemsTotal()
        );
    }

    @Test
    void shouldCalculateTotalForMultipleProducts() {
        ProductDTO first = createProduct(1, 5, 0);
        ProductDTO second = createProduct(2, 5, 0);

        second.setPrice(new BigDecimal("30.00"));

        when(catalogClient.findById(1)).thenReturn(first);
        when(catalogClient.findById(2)).thenReturn(second);

        when(catalogClient.mapByIds(anyCollection()))
                .thenAnswer(invocation -> {
                    java.util.Collection<Integer> ids =
                            invocation.getArgument(0);

                    Map<Integer, ProductDTO> result =
                            new java.util.HashMap<>();

                    if (ids.contains(1)) {
                        result.put(1, first);
                    }

                    if (ids.contains(2)) {
                        result.put(2, second);
                    }

                    return result;
                });

        cartService.add(session, 1, 2);

        CartResponse response = cartService.add(session, 2, 3);

        assertEquals(2, response.getLines().size());
        assertEquals(
                new BigDecimal("130.00"),
                response.getItemsTotal()
        );
    }

    private void mockProduct(ProductDTO product) {
        when(catalogClient.findById(product.getId()))
                .thenReturn(product);

        when(catalogClient.mapByIds(anyCollection()))
                .thenReturn(Map.of(product.getId(), product));
    }

    private ProductDTO createProduct(
            int id,
            int stock,
            int reserved
    ) {
        ProductDTO product = new ProductDTO();

        product.setId(id);
        product.setArtist("Test Artist");
        product.setName("Test Album");
        product.setPrice(new BigDecimal("20.00"));
        product.setStockQuantity(stock);
        product.setReservedQuantity(reserved);

        return product;
    }
}