package fooddelivery;

import fooddelivery.external.StripePaymentGateway;

/**
 * A hand-written fake of the Stripe gateway (a "stub"). It never touches the network:
 * it remembers the amount it was asked to charge and answers with a fixed result.
 */
class FakeStripeGateway extends StripePaymentGateway {
    private final boolean answer;
    long lastAmountInCents = -1;
    int calls = 0;

    FakeStripeGateway(boolean answer) {
        super(null);
        this.answer = answer;
    }

    @Override
    public boolean createPayment(long amount) {
        calls++;
        lastAmountInCents = amount;
        return answer;
    }
}
