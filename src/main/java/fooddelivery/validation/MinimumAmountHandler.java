package fooddelivery.validation;

import java.math.BigDecimal;

import fooddelivery.model.Order;

/** Delivery is only offered above a minimum order total. */
public class MinimumAmountHandler extends BaseOrderHandler {

    private final BigDecimal minimum;

    public MinimumAmountHandler(BigDecimal minimum) {
        this.minimum = minimum;
    }

    @Override
    protected ValidationResult check(Order order) {
        BigDecimal total = order.getTotal();
        if (total.compareTo(minimum) < 0) {
            return ValidationResult.fail("total " + total + " is below the minimum of " + minimum);
        }
        return ValidationResult.ok();
    }
}
