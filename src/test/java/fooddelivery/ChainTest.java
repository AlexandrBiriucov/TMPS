package fooddelivery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import fooddelivery.model.FoodConcrete;
import fooddelivery.model.Order;
import fooddelivery.model.OrderItem;
import fooddelivery.validation.BaseOrderHandler;
import fooddelivery.validation.NotEmptyHandler;
import fooddelivery.validation.OrderHandler;
import fooddelivery.validation.ValidationResult;

class ChainTest {

    @Test
    void validOrderPassesEveryHandler() {
        assertTrue(TestData.standardChain().handle(TestData.orderOf(TestData.steak(), 1)).valid());
    }

    @Test
    void emptyOrderIsStoppedByTheFirstHandler() {
        ValidationResult result = TestData.standardChain().handle(TestData.builder(List.of()).build());

        assertFalse(result.valid());
        assertEquals("order has no items", result.reason());
    }

    @Test
    void zeroQuantityIsRejected() {
        ValidationResult result = TestData.standardChain().handle(TestData.orderOf(TestData.steak(), 0));

        assertFalse(result.valid());
        assertTrue(result.reason().contains("quantity 0"));
    }

    @Test
    void totalBelowMinimumIsRejected() {
        Order cheap = TestData.orderOf(new FoodConcrete("Tea", new BigDecimal("2.00")), 1);

        ValidationResult result = TestData.standardChain().handle(cheap);

        assertFalse(result.valid());
        assertTrue(result.reason().contains("below the minimum"));
    }

    @Test
    void alreadyPaidOrderIsRejected() {
        Order order = TestData.orderOf(TestData.steak(), 1);
        order.pay();

        assertFalse(TestData.standardChain().handle(order).valid());
    }

    /** A rule written only for this test: added without editing any existing handler. */
    static class NoMoreThanTenItemsHandler extends BaseOrderHandler {
        int calls = 0;

        @Override
        protected ValidationResult check(Order order) {
            calls++;
            int count = order.getItems().stream().mapToInt(OrderItem::getQuantity).sum();
            return count > 10 ? ValidationResult.fail("too many items") : ValidationResult.ok();
        }
    }

    @Test
    void newHandlerIsAddedWithoutEditingExistingOnes() {
        OrderHandler chain = new NotEmptyHandler();
        chain.setNext(new NoMoreThanTenItemsHandler());

        assertFalse(chain.handle(TestData.orderOf(TestData.steak(), 11)).valid());
        assertTrue(chain.handle(TestData.orderOf(TestData.steak(), 3)).valid());
    }

    @Test
    void laterHandlersAreSkippedOnceOneFails() {
        NoMoreThanTenItemsHandler last = new NoMoreThanTenItemsHandler();
        OrderHandler chain = new NotEmptyHandler();
        chain.setNext(last);

        chain.handle(TestData.builder(List.of()).build());

        assertEquals(0, last.calls);
    }
}
