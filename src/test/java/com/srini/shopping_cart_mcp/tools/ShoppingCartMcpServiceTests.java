package com.srini.shopping_cart_mcp.tools;

import com.srini.shopping_cart_mcp.entity.CartItem;
import com.srini.shopping_cart_mcp.repository.CartItemRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShoppingCartMcpServiceTests {

    @Mock
    private CartItemRepo cartItemRepo;

    private ShoppingCartMcpService service;

    @BeforeEach
    void setUp() {
        service = new ShoppingCartMcpService(cartItemRepo);
    }

    @Test
    void addsNewProductAtCatalogUnitPrice() {
        when(cartItemRepo.findByProductId("Iphone")).thenReturn(null);

        String result = service.addToCart("Iphone", 2);

        verify(cartItemRepo).save(org.mockito.ArgumentMatchers.argThat(item ->
                item.getProductId().equals("Iphone")
                        && item.getProductName().equals("Iphone")
                        && item.getQuantity() == 2
                        && item.getPrice() == 79999.0));
        assertTrue(result.contains("Total price: 159998.0"));
    }

    @Test
    void incrementsQuantityForExistingProduct() {
        CartItem existingItem = new CartItem(1L, "MacBook Air", "MacBook Air", 1, 129999.0);
        when(cartItemRepo.findByProductId("MacBook Air")).thenReturn(existingItem);

        service.addToCart("MacBook Air", 2);

        assertEquals(3, existingItem.getQuantity());
        assertEquals(129999.0, existingItem.getPrice());
        verify(cartItemRepo).save(existingItem);
    }

    @Test
    void rejectsUnknownProductWithoutSaving() {
        assertThrows(IllegalArgumentException.class, () -> service.addToCart("Unknown", 1));

        verify(cartItemRepo, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void rejectsNonPositiveQuantityWithoutLookingUpProduct() {
        assertThrows(IllegalArgumentException.class, () -> service.addToCart("Iphone", 0));

        verify(cartItemRepo, never()).findByProductId("Iphone");
        verify(cartItemRepo, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void returnsAllCartItemsAsAList() {
        CartItem item = new CartItem(1L, "Iphone", "Iphone", 1, 79999.0);
        when(cartItemRepo.findAll()).thenReturn(List.of(item));

        assertEquals(List.of(item), service.getCart());
    }

    @Test
    void calculatesTotalUsingQuantityAndUnitPrice() {
        CartItem item = new CartItem(1L, "Iphone", "Iphone", 2, 79999.0);
        when(cartItemRepo.findAll()).thenReturn(List.of(item));

        assertEquals(159998.0, service.getCartTotal());
    }

    @Test
    void removesProductById() {
        assertEquals("Iphone removed from the cart.", service.removeCart("Iphone"));

        verify(cartItemRepo).deleteByProductId("Iphone");
    }
}
