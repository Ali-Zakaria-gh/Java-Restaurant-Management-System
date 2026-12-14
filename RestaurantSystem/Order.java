package RestaurantSystem;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private List<CartItem> items;
    private int orderId;

    public Order() {
        this.items = new ArrayList<>();
        this.orderId = (int) (Math.random() * 10000); // Random Order ID
    }

    public void addItem(MenuItem item) {
        for (CartItem cartItem : items) {
            if (cartItem.getMenuItem().getName().equals(item.getName())) {
                cartItem.increment();
                return;
            }
        }
        items.add(new CartItem(item));
    }

    public void removeItem(CartItem item) {
        items.remove(item);
    }

    public void clearOrder() {
        items.clear();
        this.orderId = (int) (Math.random() * 10000);
    }

    public List<CartItem> getItems() {
        return items;
    }

    public double getTotalPrice() {
        double total = 0;
        for (CartItem item : items) {
            total += item.getTotalPrice();
        }
        return total;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getTotalItemsCount() {
        int count = 0;
        for (CartItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }
}
