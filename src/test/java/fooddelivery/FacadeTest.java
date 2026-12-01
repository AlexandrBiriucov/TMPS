package fooddelivery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fooddelivery.model.Order;
import fooddelivery.payment.PaymentService;
import fooddelivery.service.CheckoutFacade;
import fooddelivery.service.OrderService;
import fooddelivery.validation.OrderHandler;
import fooddelivery.validation.ValidationResult;

class FacadeTest {

    /** Every stub writes its name here, so we can check WHICH calls happened and in WHAT order. */
    private List<String> calls;

    @BeforeEach
    void setUp() {
        calls = new ArrayList<>();
    }

    private OrderHandler validation(boolean result) {
        return new OrderHandler() {
            @Override
            public OrderHandler setNext(OrderHandler next) {
                return next;
            }

            @Override
            public ValidationResult handle(Order order) {
                calls.add("validate");
                return result ? ValidationResult.ok() : ValidationResult.fail("stub said no");
            }
        };
    }

    private PaymentService payment(boolean result) {
        return total -> {
            calls.add("pay " + total);
            return result;
        };
    }

    private OrderService orderService() {
        return new OrderService(null) {
            @Override
            public void placeOrder(Order order) {
                calls.add("place " + order.getStatus());
            }
        };
    }

    @Test
    void checkoutCallsTheSubsystemInTheRightOrder() {
        CheckoutFacade facade = new CheckoutFacade(payment(true), validation(true), orderService());

        boolean result = facade.checkout(TestData.orderOf(TestData.steak(), 2));

        assertTrue(result);
        // 2 x 13.50 = 27.00, and the order is already PAID when it is placed
        assertEquals(List.of("validate", "pay " + new BigDecimal("27.00"), "place PAID"), calls);
    }

    @Test
    void failedPaymentCancelsTheOrderAndDoesNotPlaceIt() {
        CheckoutFacade facade = new CheckoutFacade(payment(false), validation(true), orderService());
        Order order = TestData.orderOf(TestData.steak(), 1);

        boolean result = facade.checkout(order);

        assertFalse(result);
        assertEquals("CANCELLED", order.getStatus());
        assertEquals(List.of("validate", "pay " + new BigDecimal("13.50")), calls);
    }

    @Test
    void invalidOrderIsStoppedBeforeAnyPayment() {
        CheckoutFacade facade = new CheckoutFacade(payment(true), validation(false), orderService());
        Order order = TestData.orderOf(TestData.steak(), 1);

        boolean result = facade.checkout(order);

        assertFalse(result);
        assertEquals(List.of("validate"), calls);
        assertEquals("CREATED", order.getStatus());
    }
}
