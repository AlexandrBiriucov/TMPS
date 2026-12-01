package fooddelivery.observer;

import fooddelivery.model.Order;

/** What happened: which order moved from which state to which state. */
public record OrderStatusEvent(Order order, String from, String to) {
}
