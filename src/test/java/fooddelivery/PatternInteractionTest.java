package fooddelivery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import fooddelivery.decorator.BaconDecorator;
import fooddelivery.decorator.CheeseDecorator;
import fooddelivery.model.Food;
import fooddelivery.model.Order;
import fooddelivery.payment.PaymentAdapter;
import fooddelivery.service.CheckoutFacade;
import fooddelivery.service.OrderService;

/** Lab 2 path: Decorator -> Facade -> Adapter -> (fake) Stripe. */
class PatternInteractionTest {

    private int placedOrders = 0;

    private OrderService countingOrderService() {
        return new OrderService(null) {
            @Override
            public void placeOrder(Order order) {
                placedOrders++;
            }
        };
    }

    @Test
    void decoratedPriceTravelsThroughFacadeAndAdapterToStripe() {
        Food deluxeSteak = new BaconDecorator(new CheeseDecorator(TestData.steak())); // 18.50
        FakeStripeGateway stripe = new FakeStripeGateway(true);
        CheckoutFacade facade = new CheckoutFacade(
                new PaymentAdapter(stripe), TestData.standardChain(), countingOrderService());

        boolean result = facade.checkout(TestData.orderOf(deluxeSteak, 2));

        assertTrue(result);
        assertEquals(3700, stripe.lastAmountInCents); // 2 x 18.50 EUR = 3700 cents
        assertEquals(1, placedOrders);
    }

    @Test
    void declinedStripePaymentStopsTheCheckout() {
        FakeStripeGateway stripe = new FakeStripeGateway(false);
        CheckoutFacade facade = new CheckoutFacade(
                new PaymentAdapter(stripe), TestData.standardChain(), countingOrderService());

        boolean result = facade.checkout(TestData.orderOf(TestData.steak(), 1));

        assertFalse(result);
        assertEquals(0, placedOrders);
    }
}
