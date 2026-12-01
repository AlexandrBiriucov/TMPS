package fooddelivery.printing;

import fooddelivery.model.Order;
import fooddelivery.model.OrderItem;

public class OrderPrinting {

    public void print(Order order) {
        System.out.println("[RECEIPT] Order id: " + order.getId() + " | status: " + order.getStatus());
        System.out.println("[RECEIPT] Customer: " + order.getCustomer().getName() + " "
                + order.getCustomer().getEmail() + " " + order.getCustomer().getLocation());
        System.out.println("[RECEIPT] Restaurant: " + order.getRestaurant().getName() + " "
                + order.getRestaurant().getLocation());

        for (OrderItem item : order.getItems()) {
            System.out.println("[RECEIPT] Item: " + item.getFood().getName()
                    + " | Unit price: " + item.getFood().getPrice()
                    + " | Quantity: " + item.getQuantity()
                    + " | Subtotal: " + item.getSubTotal());
        }

        System.out.println("[RECEIPT] Total is: " + order.getTotal());
    }
}
