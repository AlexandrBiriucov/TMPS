package fooddelivery.validation;

import fooddelivery.model.Order;

/** Chain of Responsibility - the handler interface. */
public interface OrderHandler {

    /** Links the next handler and returns it, so calls can be chained: a.setNext(b).setNext(c). */
    OrderHandler setNext(OrderHandler next);

    ValidationResult handle(Order order);
}
