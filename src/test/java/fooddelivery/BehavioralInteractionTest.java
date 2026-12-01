package fooddelivery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import fooddelivery.model.Order;
import fooddelivery.observer.OrderEventPublisher;
import fooddelivery.payment.PaymentAdapter;
import fooddelivery.printing.OrderPrinting;
import fooddelivery.service.CheckoutFacade;
import fooddelivery.service.OrderService;

/** Lab 3 path: Facade -> Chain of Responsibility -> Adapter -> State -> Observer. */
class BehavioralInteractionTest {

    private CheckoutFacade facade(FakeStripeGateway stripe) {
        return new CheckoutFacade(
                new PaymentAdapter(stripe), TestData.standardChain(), new OrderService(new OrderPrinting()));
    }

    @Test
    void checkoutRunsTheChainThenChangesStateAndNotifiesObservers() {
        OrderEventPublisher events = new OrderEventPublisher();
        List<String> heard = new ArrayList<>();
        events.subscribe(e -> heard.add(e.from() + "->" + e.to()));
        FakeStripeGateway stripe = new FakeStripeGateway(true);
        Order order = TestData.orderOf(TestData.steak(), 2, events);

        assertTrue(facade(stripe).checkout(order));

        assertEquals("PREPARING", order.getStatus());
        assertEquals(List.of("CREATED->PAID", "PAID->PREPARING"), heard);
        assertEquals(2700, stripe.lastAmountInCents);
    }

    @Test
    void orderRejectedByTheChainIsNeverChargedAndNobodyIsNotified() {
        OrderEventPublisher events = new OrderEventPublisher();
        List<String> heard = new ArrayList<>();
        events.subscribe(e -> heard.add(e.to()));
        FakeStripeGateway stripe = new FakeStripeGateway(true);

        assertFalse(facade(stripe).checkout(TestData.orderOf(TestData.steak(), 0, events)));

        assertEquals(0, stripe.calls);
        assertEquals(List.of(), heard);
    }

    @Test
    void declinedPaymentCancelsTheOrderAndObserversHearIt() {
        OrderEventPublisher events = new OrderEventPublisher();
        List<String> heard = new ArrayList<>();
        events.subscribe(e -> heard.add(e.from() + "->" + e.to()));
        Order order = TestData.orderOf(TestData.steak(), 1, events);

        assertFalse(facade(new FakeStripeGateway(false)).checkout(order));

        assertEquals(List.of("CREATED->CANCELLED"), heard);
    }

    @Test
    void cancelledOrderCannotBeCheckedOutAgain() {
        FakeStripeGateway stripe = new FakeStripeGateway(true);
        Order order = TestData.orderOf(TestData.steak(), 1);
        order.cancel();

        assertFalse(facade(stripe).checkout(order));
        assertEquals(0, stripe.calls);
    }
}
