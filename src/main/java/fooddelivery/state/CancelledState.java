package fooddelivery.state;

/** Final state: the order was cancelled, nothing else is allowed. */
public class CancelledState extends AbstractOrderState {

    public static final String NAME = "CANCELLED";

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public boolean isFinal() {
        return true;
    }
}
