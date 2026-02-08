package shop;

import java.util.HashMap;
import java.util.Map;

public class ShoppingCart {
    private final Map<String, CartItem> items = new HashMap<>();
    private double discount = 0.0;

    public void addItem(String productName, double price, int quantity) {
        if (quantity <= 0) {
            return;
        }
        CartItem item = items.getOrDefault(productName, new CartItem(productName, price, 0));
        item.addQuantity(quantity);
        items.put(productName, item);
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

    public void removeItem(String productName) {
        items.remove(productName);
    }

    public double calculateTotal() {
        double subtotal = items.values().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
        return subtotal - (subtotal * discount);
    }

    public void applyDiscount(double discountPercentage) {
        this.discount = discountPercentage;
    }

    public void updateQuantity(String productName, int newQuantity) {
        if (newQuantity <= 0) {
            items.remove(productName);
        } else {
            CartItem item = items.get(productName);
            if (item != null) {
                item.quantity = newQuantity;
            }
        }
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

        public void addQuantity(int amount) {
            this.quantity += amount;
        }

        public double getPrice() {
            return price;
        }
    }
}