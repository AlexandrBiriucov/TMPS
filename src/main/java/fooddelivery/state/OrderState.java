package fooddelivery.state;

import fooddelivery.model.Order;

/**
 * State pattern - the state interface.
 * Every action returns the state the order should move to.
 * A state that does not allow an action throws {@link IllegalStateException}.
 */
public interface OrderState {

    String getName();

    OrderState pay(Order order);

    OrderState advance(Order order);

    OrderState cancel(Order order);

    /** true when no further transitions are possible. */
    default boolean isFinal() {
        return false;
    }
}
