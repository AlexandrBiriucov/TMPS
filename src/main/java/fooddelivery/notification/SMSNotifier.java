package fooddelivery.notification;

import fooddelivery.observer.OrderStatusEvent;

/** Concrete observer: tells the customer about every status change by SMS. */
public class SMSNotifier implements Notifier {

    @Override
    public void onStatusChanged(OrderStatusEvent event) {
        System.out.println("[SMS] Hi " + event.order().getCustomer().getName()
                + ", order #" + event.order().getId() + ": " + event.from() + " -> " + event.to());
    }
}
