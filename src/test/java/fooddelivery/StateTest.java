package fooddelivery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import fooddelivery.model.Order;
import fooddelivery.model.OrderItem;
import fooddelivery.state.AbstractOrderState;
import fooddelivery.state.CancelledState;
import fooddelivery.state.CreatedState;
import fooddelivery.state.DeliveredState;
import fooddelivery.state.DeliveringState;
import fooddelivery.state.OrderLifecycle;
import fooddelivery.state.OrderState;
import fooddelivery.state.PaidState;
import fooddelivery.state.PreparingState;

class StateTest {

    @Test
    void newOrderStartsAsCreated() {
        assertEquals("CREATED", TestData.orderOf(TestData.steak(), 1).getStatus());
    }

    @Test
    void orderWalksThroughTheWholeLifecycle() {
        Order order = TestData.orderOf(TestData.steak(), 1);

        order.pay();
        assertEquals("PAID", order.getStatus());
        order.advance();
        assertEquals("PREPARING", order.getStatus());
        order.advance();
        assertEquals("DELIVERING", order.getStatus());
        order.advance();
        assertEquals("DELIVERED", order.getStatus());
        assertTrue(order.isFinished());
    }

    @Test
    void createdOrderCannotBeAdvancedBeforePayment() {
        Order order = TestData.orderOf(TestData.steak(), 1);

        assertThrows(IllegalStateException.class, order::advance);
        assertEquals("CREATED", order.getStatus());
    }

    @Test
    void paidOrderCanBeCancelledButPreparingOrderCannot() {
        Order paid = TestData.orderOf(TestData.steak(), 1);
        paid.pay();
        paid.cancel();
        assertEquals("CANCELLED", paid.getStatus());

        Order cooking = TestData.orderOf(TestData.steak(), 1);
        cooking.pay();
        cooking.advance();
        assertThrows(IllegalStateException.class, cooking::cancel);
        assertEquals("PREPARING", cooking.getStatus());
    }

    @Test
    void finalStatesAllowNothing() {
        Order cancelled = TestData.orderOf(TestData.steak(), 1);
        cancelled.cancel();

        assertTrue(cancelled.isFinished());
        assertThrows(IllegalStateException.class, cancelled::pay);
        assertThrows(IllegalStateException.class, cancelled::advance);
        assertThrows(IllegalStateException.class, cancelled::cancel);
    }

    @Test
    void paidOrderCannotBePaidTwice() {
        Order order = TestData.orderOf(TestData.steak(), 1);
        order.pay();

        assertThrows(IllegalStateException.class, order::pay);
        assertFalse(order.isFinished());
    }

    /** A state written only for this test: no existing state class was edited to add it. */
    static class ReadyForPickupState extends AbstractOrderState {
        @Override
        public String getName() {
            return "READY_FOR_PICKUP";
        }

        @Override
        public OrderState advance(Order order) {
            return nextStep(order);
        }
    }

    @Test
    void newStateIsAddedWithANewClassAndALifecycleOnly() {
        OrderLifecycle withPickup = new OrderLifecycle.Builder()
                .step(new CreatedState())
                .step(new PaidState())
                .step(new PreparingState())
                .step(new ReadyForPickupState())
                .step(new DeliveringState())
                .step(new DeliveredState())
                .cancelledState(new CancelledState())
                .build();
        Order order = TestData.builder(List.of(new OrderItem(TestData.steak(), 1)))
                .lifecycle(withPickup)
                .build();

        order.pay();
        order.advance();
        order.advance();
        assertEquals("READY_FOR_PICKUP", order.getStatus());
        order.advance();
        assertEquals("DELIVERING", order.getStatus());
    }
}
