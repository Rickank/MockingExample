package shop;

import java.util.HashMap;
import java.util.Map;

public class ShoppingCart {
    private final Map<String, CartItem> items = new HashMap<>();

    public void addItem(String productName, double price, int quantity) {
        items.put(productName, new CartItem(productName, price, quantity));
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getNumberOfDifferentProducts() {
        return items.size();
    }

    public int getTotalItems() {
        return items.values().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    private static class CartItem {
        private final String productName;
        private final double price;
        private int quantity;

        public CartItem(String productName, double price, int quantity) {
            this.productName = productName;
            this.price = price;
            this.quantity = quantity;
        }

        public int getQuantity() {
            return quantity;
        }
    }
}