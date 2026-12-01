package fooddelivery.observer;

import java.util.ArrayList;
import java.util.List;

/** Observer pattern - the concrete subject. Keeps the subscribers and broadcasts events. */
public class OrderEventPublisher implements OrderSubject {

    private final List<OrderObserver> observers = new ArrayList<>();

    @Override
    public void subscribe(OrderObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
            System.out.println("[OBSERVER] " + observer.getClass().getSimpleName() + " subscribed");
        }
    }

    @Override
    public void unsubscribe(OrderObserver observer) {
        if (observers.remove(observer)) {
            System.out.println("[OBSERVER] " + observer.getClass().getSimpleName() + " unsubscribed");
        }
    }

    @Override
    public void notifyObservers(OrderStatusEvent event) {
        // iterate over a copy so an observer may unsubscribe while being notified
        for (OrderObserver observer : List.copyOf(observers)) {
            observer.onStatusChanged(event);
        }
    }

    public int subscriberCount() {
        return observers.size();
    }
}
