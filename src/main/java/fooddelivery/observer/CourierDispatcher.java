package fooddelivery.observer;

import fooddelivery.model.Order;
import fooddelivery.state.DeliveredState;
import fooddelivery.state.PreparingState;

/** Concrete observer: assigns a courier once cooking starts, frees them after delivery. */
public class CourierDispatcher implements OrderObserver {

    @Override
    public void onStatusChanged(OrderStatusEvent event) {
        Order order = event.order();
        if (PreparingState.NAME.equals(event.to())) {
            System.out.println("[COURIER] Courier assigned to order #" + order.getId()
                    + ": pick up at " + order.getRestaurant().getName()
                    + ", deliver to " + order.getCustomer().getLocation());
        } else if (DeliveredState.NAME.equals(event.to())) {
            System.out.println("[COURIER] Order #" + order.getId() + " delivered, courier is free");
        }
    }
}
