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

    @Test
    void shouldAddSameProductTwiceAndIncreaseQuantity() {
        // Given
        String productName = "Apple";
        double productPrice = 10.0;

        // When
        cart.addItem(productName, productPrice, 2);
        cart.addItem(productName, productPrice, 3);

        // Then
        assertThat(cart.getNumberOfDifferentProducts()).isEqualTo(1);
        assertThat(cart.getTotalItems()).isEqualTo(5);
    }

    @Test
    void shouldRemoveItemFromCart() {
        // Given
        String appleProduct = "Apple";
        String bananaProduct = "Banana";
        cart.addItem(appleProduct, 10.0, 2);
        cart.addItem(bananaProduct, 5.0, 3);

        // When
        cart.removeItem(appleProduct);

        // Then
        assertThat(cart.getNumberOfDifferentProducts()).isEqualTo(1);
        assertThat(cart.getTotalItems()).isEqualTo(3);
        assertThat(cart.isEmpty()).isFalse();
    }

    @Test
    void shouldCalculateTotalPrice() {
        // Given
        String appleProduct = "Apple";
        String bananaProduct = "Banana";
        double applePrice = 10.0;
        double bananaPrice = 5.0;
        int appleQuantity = 2;
        int bananaQuantity = 3;

        cart.addItem(appleProduct, applePrice, appleQuantity);
        cart.addItem(bananaProduct, bananaPrice, bananaQuantity);

        // When
        double total = cart.calculateTotal();

        // Then
        assertThat(total).isEqualTo(35.0);
    }

    @Test
    void shouldApplyPercentageDiscountToTotal() {
        // Given
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Apple", 10.0, 2);    // 20.0
        cart.addItem("Banana", 5.0, 3);    // 15.0
        // Total = 35.0

        // When
        cart.applyDiscount(0.10);  // 10% rabatt
        double total = cart.calculateTotal();

        // Then
        assertThat(total).isEqualTo(31.5);  // 35.0 - 3.5 = 31.5
    }

    @Test
    void shouldUpdateQuantityOfExistingProduct() {
        // Given
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Apple", 10.0, 2);

        // When
        cart.updateQuantity("Apple", 5);

        // Then
        assertThat(cart.getTotalItems()).isEqualTo(5);
        assertThat(cart.calculateTotal()).isEqualTo(50.0);  // 5 × 10.0
    }

    @Test
    void shouldRemoveProductWhenQuantityUpdatedToZero() {
        // Given
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Apple", 10.0, 3);
        assertThat(cart.getNumberOfDifferentProducts()).isEqualTo(1);

        // When
        cart.updateQuantity("Apple", 0);

        // Then
        assertThat(cart.isEmpty()).isTrue();
        assertThat(cart.getNumberOfDifferentProducts()).isEqualTo(0);
        assertThat(cart.calculateTotal()).isEqualTo(0.0);
    }

    @Test
    void shouldNotAddItemWithNegativeQuantity() {
        // Given
        ShoppingCart cart = new ShoppingCart();

        // When
        cart.addItem("Apple", 10.0, -5);

        // Then
        assertThat(cart.isEmpty()).isTrue();
        assertThat(cart.getTotalItems()).isEqualTo(0);
    }

    @Test
    void shouldNotAddItemWithZeroQuantity() {
        // Given
        ShoppingCart cart = new ShoppingCart();

        // When
        cart.addItem("Apple", 10.0, 0);

        // Then
        assertThat(cart.isEmpty()).isTrue();
        assertThat(cart.getNumberOfDifferentProducts()).isEqualTo(0);
    }
}