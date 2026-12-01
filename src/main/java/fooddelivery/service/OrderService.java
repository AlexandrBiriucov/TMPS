package fooddelivery.service;

import fooddelivery.model.Order;
import fooddelivery.printing.OrderPrinting;

/**
 * Hands a paid order to the restaurant: prints the receipt and starts preparation.
 * Notifying people is no longer done here; observers react to the state change instead.
 */
public class OrderService {

    private final OrderPrinting printer;

    public OrderService(OrderPrinting printer) {
        this.printer = printer;
    }

    public void placeOrder(Order order) {
        printer.print(order);
        order.advance(); // PAID -> PREPARING
    }
}
