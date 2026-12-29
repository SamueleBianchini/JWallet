package project.model.card;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import project.model.Transaction;
import project.utility.DataUtility;

/**
 * Tests for the credit card.
 */
class TestCreditCard {

    private static final BigDecimal LIMIT = new BigDecimal("1000");
    private static final BigDecimal RATE = new BigDecimal("5");
    private static final BigDecimal PAYMENT = new BigDecimal("200");

    private CreditCard card;

    /**
     * Creates a new card with a limit of 1000 and an interest of 5% before each test.
     */
    @BeforeEach
    void setUp() {
        card = newCard(DataUtility.EXPIRY_DATE, RATE);
    }

    /**
     * Wrong values in the constructor must throw an exception.
     */
    @Test
    void testConstructor() {
        //Negative credit limit
        assertThrows(IllegalArgumentException.class, () -> new CreditCard(
            DataUtility.CARD_NUMBER, DataUtility.NAME, DataUtility.EXPIRY_DATE, DataUtility.CVV, DataUtility.PIN,
            DataUtility.NEG_AMOUNT, RATE));
        //
        assertThrows(IllegalArgumentException.class, () -> new CreditCard(
            DataUtility.CARD_NUMBER, DataUtility.NAME, DataUtility.EXPIRY_DATE, DataUtility.CVV, DataUtility.PIN,
            LIMIT, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> newCard(null, RATE));
    }

    /**
     * A payment adds to the debt, and the card cannot go over the limit.
     */
    @Test
    void testPayment() {
        assertTrue(card.executePayment(PAYMENT, DataUtility.DATE, DataUtility.CAUSE, DataUtility.OTHER_IBAN));
        assertTrue(card.canAfford(LIMIT.subtract(PAYMENT)));
        assertFalse(card.canAfford(LIMIT));
        assertFalse(card.executePayment(LIMIT, DataUtility.DATE, DataUtility.CAUSE, DataUtility.OTHER_IBAN));
        assertEquals(1, history().size());
        assertThrows(IllegalArgumentException.class,
            () -> card.executePayment(DataUtility.NEG_AMOUNT, DataUtility.DATE, DataUtility.CAUSE, DataUtility.OTHER_IBAN));
    }

    /**
     * A frozen or expired card cannot pay.
     */
    @Test
    void testFrozenAndExpired() {
        card.freeze();
        assertFalse(card.executePayment(PAYMENT, DataUtility.DATE, DataUtility.CAUSE, DataUtility.OTHER_IBAN));
        card.unfreeze();
        assertTrue(card.canAfford(PAYMENT));

        final CreditCard expired = newCard(LocalDate.now().minusDays(1), RATE);
        assertFalse(expired.executePayment(PAYMENT, DataUtility.DATE, DataUtility.CAUSE, DataUtility.OTHER_IBAN));
    }

    /**
     * The amount due is the debt plus the interest, rounded to cents.
     */
    @Test
    void testAmountDue() {
        assertEquals(0, card.getAmountDue().signum());
        card.executePayment(PAYMENT, DataUtility.DATE, DataUtility.CAUSE, DataUtility.OTHER_IBAN);
        assertEquals(new BigDecimal("210.00"), card.getAmountDue());

        final CreditCard halfRate = newCard(DataUtility.EXPIRY_DATE, new BigDecimal("2.5"));
        halfRate.executePayment(new BigDecimal("33.33"), DataUtility.DATE, DataUtility.CAUSE, DataUtility.OTHER_IBAN);
        assertEquals(new BigDecimal("34.16"), halfRate.getAmountDue());
    }

    /*
     * This test is not supposed to be here but on the test for the masterController
     * Closing the month saves the payment and sets the debt to zero.
    @Test
    void testEndMonth() {
        card.endMonth(DataUtility.DATE, DataUtility.IBAN);
        assertTrue(history().isEmpty());

        card.executePayment(PAYMENT, DataUtility.DATE, DataUtility.CAUSE, DataUtility.OTHER_IBAN);
        card.endMonth(DataUtility.DATE, DataUtility.IBAN);
        assertEquals(0, card.getAmountDue().signum());
        assertTrue(card.canAfford(LIMIT));

        final Transaction settlement = history().get(1);
        assertEquals(PAYMENT, settlement.amount());
        assertEquals(new BigDecimal("10.00"), settlement.fee());
        assertTrue(settlement.isPositive());
        assertEquals(DataUtility.IBAN, settlement.otherParty());
        assertThrows(IllegalArgumentException.class, () -> card.endMonth(null, DataUtility.IBAN));
        assertThrows(IllegalArgumentException.class, () -> card.endMonth(DataUtility.DATE, DataUtility.BLANK));
    }*/

    /**
     * This method is used by the other tests to simplify the operation of creating a new card.
     * 
     * @param expiry the expiry date.
     * @param rate the interest rate.
     * 
     * @return the newly created card
     */
    private CreditCard newCard(final LocalDate expiry, final BigDecimal rate) {
        return new CreditCard(DataUtility.CARD_NUMBER, DataUtility.NAME, expiry, DataUtility.CVV, DataUtility.PIN, LIMIT, rate);
    }

    /**
     * This method is used by the other tests to simplify the operation of filtering the transactions history.
     * 
     * @return the list of transactions.
     */
    private List<Transaction> history() {
        return card.getTransactionHistory(
            Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
    }
}
