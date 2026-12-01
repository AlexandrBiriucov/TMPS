package fooddelivery.notification;

import fooddelivery.observer.OrderStatusEvent;

/** Concrete observer: tells the customer about every status change by e-mail. */
public class EmailNotifier implements Notifier {

    @Override
    public void onStatusChanged(OrderStatusEvent event) {
        System.out.println("[EMAIL] To " + event.order().getCustomer().getEmail()
                + ": your order #" + event.order().getId() + " is now " + event.to());
    }
}
