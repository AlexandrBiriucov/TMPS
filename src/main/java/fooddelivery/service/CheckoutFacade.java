package fooddelivery.service;

import fooddelivery.model.Order;
import fooddelivery.payment.PaymentService;
import fooddelivery.validation.OrderHandler;
import fooddelivery.validation.ValidationResult;

/**
 * Facade (Lab 2): one call runs the whole checkout.
 * In Lab 3 it is also the meeting point of the behavioral patterns:
 * Chain of Responsibility validates, the Adapter pays, the order's State changes,
 * and every state change is broadcast to the Observers.
 * It only knows interfaces: OrderHandler, PaymentService.
 */
public class CheckoutFacade {

    private final PaymentService paymentService;
    private final OrderHandler validationChain;
    private final OrderService orderService;

    public CheckoutFacade(PaymentService paymentService, OrderHandler validationChain, OrderService orderService) {
        this.paymentService = paymentService;
        this.validationChain = validationChain;
        this.orderService = orderService;
    }

    public boolean checkout(Order order) {
        System.out.println("[FACADE] Checkout started for order #" + order.getId());

        ValidationResult validation = validationChain.handle(order);
        if (!validation.valid()) {
            System.out.println("[FACADE] Checkout rejected: " + validation.reason());
            return false;
        }

        if (!paymentService.pay(order.getTotal())) {
            System.out.println("[FACADE] Payment declined");
            order.cancel();
            return false;
        }

        order.pay();
        orderService.placeOrder(order);
        return true;
    }
}
