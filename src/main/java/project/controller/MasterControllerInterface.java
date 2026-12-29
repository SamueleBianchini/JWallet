package project.controller;

import java.util.List;

import project.model.card.DebitCard;
import project.model.card.PrepaidCard;

/**
 * This is the interface for the MasterController.
 * The MasterController will have many purposes:
 * It should be used to check the input during the login.
 * After the login it should create every class needed by the application, as this situation
 * is considered the true start of the application. (The classes needed are the BankAccount, all the cards and
 * the assets/investments)
 * It should also be the responsible of switching between different views.
 */
public interface MasterControllerInterface {

    /**
     * This method is the getter for the list of prepaid cards.
     * 
     * @return an immodifyable copy of the PrepaidCards list.
     */
    List<PrepaidCard> getPrepaidCards();

    /**
     * This method is used to get a specific Prepaidcard, chosen by its card number.
     * 
     * @param cardNumber a string containing the number of the chosen card.
     * @return the chosen prepaid card.
     */
    PrepaidCard getSinglePrepaidCard(String cardNumber);

    /**
     * This method is the getter for the debit card of the user.
     *
     * @return the debit card created after the login.
     */
    DebitCard getDebitCard();

    /**
     * This method is used to open the bankAccountView.
     * Similar methods will need to be created for every other view once they are created.
     * These methods will also be used by the views to switch between them.
     */
    void openBankAccountView();
}
