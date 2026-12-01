package fooddelivery.state;

import fooddelivery.model.Order;

/** The order exists but has not been paid. It can be paid or cancelled. */
public class CreatedState extends AbstractOrderState {

    public static final String NAME = "CREATED";

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public OrderState pay(Order order) {
        return nextStep(order);
    }

    @Override
    public OrderState cancel(Order order) {
        return order.getLifecycle().cancelled();
    }
}
