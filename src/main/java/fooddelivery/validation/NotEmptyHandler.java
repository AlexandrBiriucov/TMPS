package fooddelivery.validation;

import fooddelivery.model.Order;

/** The order must exist and contain at least one item. */
public class NotEmptyHandler extends BaseOrderHandler {

    @Override
    protected ValidationResult check(Order order) {
        if (order == null) {
            return ValidationResult.fail("order is missing");
        }
        if (order.getItems() == null || order.getItems().isEmpty()) {
            return ValidationResult.fail("order has no items");
        }
        return ValidationResult.ok();
    }
}
