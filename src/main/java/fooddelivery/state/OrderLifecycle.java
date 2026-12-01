package fooddelivery.state;

import java.util.ArrayList;
import java.util.List;

/**
 * The ordered list of regular steps an order goes through, plus the cancelled state.
 *
 * States ask the lifecycle for their successor instead of creating it themselves,
 * so a new state (for example "READY_FOR_PICKUP") is added by writing one new class
 * and listing it in a lifecycle; no existing state class has to change.
 */
public final class OrderLifecycle {

    private final List<OrderState> steps;
    private final OrderState cancelled;

    private OrderLifecycle(Builder builder) {
        this.steps = List.copyOf(builder.steps);
        this.cancelled = builder.cancelled;
    }

    /** CREATED -> PAID -> PREPARING -> DELIVERING -> DELIVERED, with CANCELLED on the side. */
    public static OrderLifecycle standard() {
        return new Builder()
                .step(new CreatedState())
                .step(new PaidState())
                .step(new PreparingState())
                .step(new DeliveringState())
                .step(new DeliveredState())
                .cancelledState(new CancelledState())
                .build();
    }

    public OrderState initial() {
        return steps.get(0);
    }

    public OrderState nextAfter(OrderState current) {
        int index = steps.indexOf(current);
        if (index < 0 || index == steps.size() - 1) {
            throw new IllegalStateException("No step after " + current.getName());
        }
        return steps.get(index + 1);
    }

    public OrderState cancelled() {
        return cancelled;
    }

    public List<OrderState> getSteps() {
        return steps;
    }

    public static class Builder {
        private final List<OrderState> steps = new ArrayList<>();
        private OrderState cancelled;

        public Builder step(OrderState state) {
            steps.add(state);
            return this;
        }

        public Builder cancelledState(OrderState state) {
            this.cancelled = state;
            return this;
        }

        public OrderLifecycle build() {
            if (steps.isEmpty() || cancelled == null) {
                throw new IllegalStateException("A lifecycle needs at least one step and a cancelled state");
            }
            return new OrderLifecycle(this);
        }
    }
}
