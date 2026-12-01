package fooddelivery.state;

import fooddelivery.model.Order;

/** Paid, but the kitchen has not started yet, so the customer can still cancel. */
public class PaidState extends AbstractOrderState {

    public static final String NAME = "PAID";

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public OrderState advance(Order order) {
        return nextStep(order);
    }

    @Override
    public OrderState cancel(Order order) {
        return order.getLifecycle().cancelled();
    }
}
