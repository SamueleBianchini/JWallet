package project.model.card;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import project.model.Transaction;
import project.utility.DataUtility;

/**
 * This is the test class for the DebitCard.
 */
class TestDebitCard {

    /**
     * This method is used by the other tests to simplify the creation of a new card.
     *
     * @param expiryDate the expiry date of the card.
     * @return the newly created card.
     */
    private static DebitCard createCard(final LocalDate expiryDate) {
        return new DebitCard(DataUtility.CARD_NUMBER, DataUtility.NAME, expiryDate, DataUtility.CVV, DataUtility.PIN);
    }

    /**
     * This method is used by the other tests to get all the transactions of the card, without any filter.
     *
     * @param card the card to read.
     * @return the list of its transactions.
     */
    private static List<Transaction> history(final DebitCard card) {
        return card.getTransactionHistory(
            Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
    }

    /**
     * A valid payment must be accepted and registered in the history.
     */
    @Test
    void testValidPayment() {
        final LocalDate today = LocalDate.now();
        final DebitCard card = createCard(today.plusYears(1));

        assertTrue(card.executePayment(DataUtility.AMOUNT, today, DataUtility.CAUSE, DataUtility.OTHER_IBAN));

        final List<Transaction> transactions = history(card);
        assertEquals(1, transactions.size());
        assertEquals(DataUtility.AMOUNT, transactions.get(0).amount());
        assertFalse(transactions.get(0).isPositive());
    }

    /**
     * A frozen card must refuse the payment and register nothing.
     */
    @Test
    void testFrozenCard() {
        final LocalDate today = LocalDate.now();
        final DebitCard card = createCard(today.plusYears(1));
        card.freeze();

        assertFalse(card.executePayment(DataUtility.AMOUNT, today, DataUtility.CAUSE, DataUtility.OTHER_IBAN));
        assertEquals(0, history(card).size());
    }

    /**
     * An expired card must refuse the payment and register nothing.
     */
    @Test
    void testExpiredCard() {
        final LocalDate today = LocalDate.now();
        final DebitCard card = createCard(today.minusDays(1));

        assertFalse(card.executePayment(DataUtility.AMOUNT, today, DataUtility.CAUSE, DataUtility.OTHER_IBAN));
        assertEquals(0, history(card).size());
    }

    /**
     * A payment of zero must be rejected with an exception and register nothing.
     */
    @Test
    void testZeroAmount() {
        final LocalDate today = LocalDate.now();
        final DebitCard card = createCard(today.plusYears(1));

        try {
            card.executePayment(BigDecimal.ZERO, today, DataUtility.CAUSE, DataUtility.OTHER_IBAN);
            fail("The payment should have been rejected");
        } catch (final IllegalArgumentException e) {
            assertEquals(0, history(card).size());
        }
    }
}
