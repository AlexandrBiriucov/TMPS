package fooddelivery.state;

import fooddelivery.model.Order;

/** The kitchen is cooking: the order can only move forward. */
public class PreparingState extends AbstractOrderState {

    public static final String NAME = "PREPARING";

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public OrderState advance(Order order) {
        return nextStep(order);
    }
}
