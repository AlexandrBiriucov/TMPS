package fooddelivery.observer;

import fooddelivery.model.Order;
import fooddelivery.model.OrderItem;
import fooddelivery.state.CancelledState;
import fooddelivery.state.PaidState;

/** Concrete observer: the restaurant's kitchen screen. Cares only about PAID and CANCELLED. */
public class KitchenDisplay implements OrderObserver {

    @Override
    public void onStatusChanged(OrderStatusEvent event) {
        Order order = event.order();
        if (PaidState.NAME.equals(event.to())) {
            System.out.println("[KITCHEN] New ticket for order #" + order.getId() + ":");
            for (OrderItem item : order.getItems()) {
                System.out.println("[KITCHEN]   " + item.getQuantity() + " x " + item.getFood().getName());
            }
        } else if (CancelledState.NAME.equals(event.to()) && PaidState.NAME.equals(event.from())) {
            // only paid orders ever reached the kitchen
            System.out.println("[KITCHEN] Ticket for order #" + order.getId() + " removed (cancelled)");
        }
    }
}
