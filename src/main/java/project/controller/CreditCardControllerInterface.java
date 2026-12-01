package project.controller;

import java.math.BigDecimal;
import java.util.List;

import project.model.Transaction;

/**
 * The controller of the credit card.
 * The view gives it the text written by the user; the controller checks it,
 * converts it and calls the model. If something is wrong it throws an
 * IllegalArgumentException, whose message the view shows to the user.
 */
public interface CreditCardControllerInterface {

    /**
     * Gets the card number with only the last digits visible.
     *
     * @return the masked card number.
     */
    String getMaskedCardNumber();

    /**
     * Gets the money to pay at the end of the month (debt plus interest).
     *
     * @return the amount due.
     */
    BigDecimal getAmountDue();

    /**
     * Tells if the card is frozen.
     *
     * @return true if the card is frozen.
     */
    boolean isFrozen();

    /**
     * Gets all the operations made with the card.
     *
     * @return the list of transactions.
     */
    List<Transaction> getTransactions();

    /**
     * Pays with the card.
     *
     * @param amount the amount, as written by the user.
     * @param date the date, as written by the user (dd/MM/yyyy).
     * @param cause the reason of the payment.
     * @param destination who receives the money.
     * @throws IllegalArgumentException if the input is wrong, or the card is frozen,
     *      expired or over the limit.
     */
    void pay(String amount, String date, String cause, String destination);

    /**
     * Closes the month: takes the amount due from the bank account and sets the card debt to zero.
     *
     * @param date the date, as written by the user (dd/MM/yyyy).
     * @throws IllegalArgumentException if the date is wrong, there is nothing to pay
     *      or the bank account does not have enough money.
     */
    void endMonth(String date);

    /**
     * Freezes the card: it cannot pay until it is unfrozen.
     */
    void freeze();

    /**
     * Unfreezes the card.
     */
    void unfreeze();
}
