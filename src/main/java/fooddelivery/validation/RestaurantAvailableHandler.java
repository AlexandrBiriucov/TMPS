package fooddelivery.validation;

import fooddelivery.model.Order;

/** The order needs a restaurant, and the restaurant must accept it. */
public class RestaurantAvailableHandler extends BaseOrderHandler {

    @Override
    protected ValidationResult check(Order order) {
        if (order.getRestaurant() == null) {
            return ValidationResult.fail("no restaurant selected");
        }
        if (!order.getRestaurant().sendResponse()) {
            return ValidationResult.fail(order.getRestaurant().getName() + " did not accept the order");
        }
        return ValidationResult.ok();
    }
}
