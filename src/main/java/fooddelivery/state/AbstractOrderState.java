package fooddelivery.state;

import fooddelivery.model.Order;

/**
 * Base class for concrete states: by default every action is refused.
 * A concrete state only overrides the actions it allows.
 */
public abstract class AbstractOrderState implements OrderState {

    @Override
    public OrderState pay(Order order) {
        throw refuse(order, "be paid");
    }

    @Override
    public OrderState advance(Order order) {
        throw refuse(order, "be advanced");
    }

    @Override
    public OrderState cancel(Order order) {
        throw refuse(order, "be cancelled");
    }

    /** The next regular step, taken from the order's lifecycle (not hardcoded here). */
    protected OrderState nextStep(Order order) {
        return order.getLifecycle().nextAfter(this);
    }

    protected IllegalStateException refuse(Order order, String action) {
        return new IllegalStateException(
                "Order #" + order.getId() + " cannot " + action + " while " + getName());
    }

    @Override
    public String toString() {
        return getName();
    }
}
