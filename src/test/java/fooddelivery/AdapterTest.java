package fooddelivery;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import fooddelivery.payment.PaymentAdapter;
import fooddelivery.payment.PaymentService;

class AdapterTest {

    @Test
    void translatesEuroAmountsIntoCentsForStripe() {
        FakeStripeGateway stripe = new FakeStripeGateway(true);
        // the client only sees the PaymentService interface
        PaymentService payment = new PaymentAdapter(stripe);

        payment.pay(new BigDecimal("12.50"));
        assertEquals(1250, stripe.lastAmountInCents);

        payment.pay(new BigDecimal("0.99"));
        assertEquals(99, stripe.lastAmountInCents);
    }

    @Test
    void returnsTrueWhenStripeConfirmsThePayment() {
        FakeStripeGateway stripe = new FakeStripeGateway(true);

        assertTrue(new PaymentAdapter(stripe).pay(new BigDecimal("10.00")));
    }

    @Test
    void returnsFalseWhenStripeDeclinesThePayment() {
        FakeStripeGateway stripe = new FakeStripeGateway(false);

        assertAll(
                () -> assertFalse(new PaymentAdapter(stripe).pay(new BigDecimal("10.00"))),
                () -> assertEquals(1, stripe.calls));
    }
}
