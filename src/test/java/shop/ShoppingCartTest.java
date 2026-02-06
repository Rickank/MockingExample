package shop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class ShoppingCartTest {

    private ShoppingCart cart;

    @BeforeEach
    void setUp() {
        cart = new ShoppingCart();
    }

    @Test
    void shouldReturnTrueWhenCartIsEmpty() {
        // When/Then
        assertThat(cart.isEmpty()).isTrue();
    }

    @Test
    void shouldAddSingleProductWithQuantityToEmptyCart() {
        // Given
        String productName = "Apple";
        double productPrice = 10.0;
        int quantity = 2;

        // When
        cart.addItem(productName, productPrice, quantity);

        // Then
        assertThat(cart.isEmpty()).isFalse();
        assertThat(cart.getNumberOfDifferentProducts()).isEqualTo(1);
        assertThat(cart.getTotalItems()).isEqualTo(2);
    }
}