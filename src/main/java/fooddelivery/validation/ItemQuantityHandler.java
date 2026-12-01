package fooddelivery.validation;

import fooddelivery.model.Order;
import fooddelivery.model.OrderItem;

/** Every item must be present and ordered at least once. */
public class ItemQuantityHandler extends BaseOrderHandler {

    @Override
    protected ValidationResult check(Order order) {
        for (OrderItem item : order.getItems()) {
            if (item == null || item.getFood() == null) {
                return ValidationResult.fail("order contains an empty item");
            }
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                return ValidationResult.fail("'" + item.getFood().getName() + "' has quantity " + item.getQuantity());
            }
        }
        return ValidationResult.ok();
    }
}
