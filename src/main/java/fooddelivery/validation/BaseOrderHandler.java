package fooddelivery.validation;

import fooddelivery.model.Order;

/**
 * Template for every handler: run its own check, stop the chain on failure,
 * otherwise pass the order to the next handler.
 */
public abstract class BaseOrderHandler implements OrderHandler {

    private OrderHandler next;

    @Override
    public OrderHandler setNext(OrderHandler next) {
        this.next = next;
        return next;
    }

    @Override
    public final ValidationResult handle(Order order) {
        ValidationResult result = check(order);
        if (!result.valid()) {
            System.out.println("[CHAIN] x " + getClass().getSimpleName() + " stopped the order: " + result.reason());
            return result;
        }
        System.out.println("[CHAIN] v " + getClass().getSimpleName() + " passed");
        return next == null ? ValidationResult.ok() : next.handle(order);
    }

    /** The single rule this handler is responsible for. */
    protected abstract ValidationResult check(Order order);
}
