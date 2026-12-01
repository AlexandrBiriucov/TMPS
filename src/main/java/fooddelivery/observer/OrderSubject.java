package fooddelivery.observer;

/** Observer pattern - the subject interface. Observers can join and leave at runtime. */
public interface OrderSubject {

    void subscribe(OrderObserver observer);

    void unsubscribe(OrderObserver observer);

    void notifyObservers(OrderStatusEvent event);
}
