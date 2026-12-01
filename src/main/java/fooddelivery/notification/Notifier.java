package fooddelivery.notification;

import fooddelivery.observer.OrderObserver;

/**
 * A customer-facing notification channel (Lab 1 Factory Method product).
 * In Lab 3 every channel is an {@link OrderObserver}, so the factories now
 * produce observers that can be subscribed to order events.
 */
public interface Notifier extends OrderObserver {
}
