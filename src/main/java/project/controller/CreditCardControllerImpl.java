package project.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

import project.model.Transaction;
import project.model.card.CreditCard;
import project.utility.DialogUtils;
import project.utility.InputValidator;

/**
 * Implementation of {@link CreditCardControllerInterface}.
 */
public final class CreditCardControllerImpl implements CreditCardControllerInterface {

    private final CreditCard card;

    /**
     * Creates the controller.
     *
     * @param card the credit card to control.
     */
    public CreditCardControllerImpl(final CreditCard card) {
        InputValidator.checkArgument(card, p -> true, "Credit card");
        this.card = card;
    }

    @Override
    public String getMaskedCardNumber() {
        return card.getMaskedCardNumber();
    }

    @Override
    public BigDecimal getAmountDue() {
        return card.getAmountDue();
    }

    @Override
    public boolean isFrozen() {
        return card.isFrozen();
    }

    @Override
    public List<Transaction> getTransactions() {
        return card.getTransactionHistory(
            //all empty filters
            Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
    }

    @Override
    public void pay(final String amount, final String date, final String cause, final String destination) {
        final BigDecimal parsedAmount = parseAmount(amount);
        final LocalDate parsedDate = parseDate(date);
        InputValidator.checkArgument(cause, p -> !p.isBlank(), "Cause");
        InputValidator.checkArgument(destination, p -> !p.isBlank(), "Destination");
        if (!card.executePayment(parsedAmount, parsedDate, cause, destination)) {
            throw new IllegalArgumentException("Payment refused: the card is frozen, expired or over the limit");
        }
    }

    @Override
    public void endMonth(final String date) {
        /* The part of this method which involves the bankAccount is not supposed to be here but inside the masterController
        final LocalDate parsedDate = parseDate(date);
        final BigDecimal due = card.getAmountDue();
        if (due.signum() == 0) {
            throw new IllegalArgumentException("There is nothing to pay");
        }
        if (!bankAccount.preAuthorize(due)) {
            throw new IllegalArgumentException("Not enough balance on the bank account");
        }
        card.endMonth(parsedDate, bankAccount.getIban());
        bankAccount.executeTransaction(new Transaction(
            due, BigDecimal.ZERO, false, parsedDate, "Credit card monthly payment", card.getCardNumber()));*/
    }

    @Override
    public void freeze() {
        card.freeze();
    }

    @Override
    public void unfreeze() {
        card.unfreeze();
    }

    /**
     * Turns the text into an amount greater than zero.
     *
     * @param amount the text written by the user.
     * @return the amount.
     */
    private static BigDecimal parseAmount(final String amount) {
        final BigDecimal parsed = DialogUtils.getBigDecimalValue(amount);
        if (parsed.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        return parsed;
    }

    /**
     * Turns the text (dd/MM/yyyy) into a date.
     *
     * @param date the text written by the user.
     * @return the date.
     */
    private static LocalDate parseDate(final String date) {
        try {
            return DialogUtils.getLocalDateValue(date);
        } catch (final DateTimeParseException e) {
            throw new IllegalArgumentException("Date is not valid, use dd/MM/yyyy", e);
        }
    }
}
