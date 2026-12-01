package fooddelivery.state;

import fooddelivery.model.Order;

/** A courier is on the way: the order can only move forward. */
public class DeliveringState extends AbstractOrderState {

    public static final String NAME = "DELIVERING";

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public OrderState advance(Order order) {
        return nextStep(order);
    }
}
