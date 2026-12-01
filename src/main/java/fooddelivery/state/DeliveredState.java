package fooddelivery.state;

/** Final state: the customer has the food, nothing else is allowed. */
public class DeliveredState extends AbstractOrderState {

    public static final String NAME = "DELIVERED";

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public boolean isFinal() {
        return true;
    }
}
