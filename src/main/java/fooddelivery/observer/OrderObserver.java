package fooddelivery.observer;

/** Observer pattern - the observer interface. Called after every order state change. */
public interface OrderObserver {

    void onStatusChanged(OrderStatusEvent event);
}
