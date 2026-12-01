package fooddelivery.validation;

import fooddelivery.model.Order;

/** Only an order still in its initial state (CREATED) may be checked out, so nobody pays twice. */
public class OrderStatusHandler extends BaseOrderHandler {

    @Override
    protected ValidationResult check(Order order) {
        String initial = order.getLifecycle().initial().getName();
        if (!initial.equals(order.getStatus())) {
            return ValidationResult.fail("order is " + order.getStatus() + ", only " + initial + " orders can be checked out");
        }
        return ValidationResult.ok();
    }
}
