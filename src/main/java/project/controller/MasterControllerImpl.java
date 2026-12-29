package project.controller;

/*import java.math.BigDecimal;*/
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;

import project.model.BankAccountImpl;
/*import project.model.card.CreditCard;*/
import project.model.card.DebitCard;
import project.model.card.PrepaidCard;
import project.view.BankAccountView;

/**
 * This is the MasterController for the project, and as such it will have many purposes.
 * It should be created by the LoginController, and it should create every class needed
 * by the application, as this situation is considered the true start of the application.
 * (The classes needed are the BankAccount, all the cards and the assets/investments)
 * It should also be the responsible of switching between different views.
 */
public class MasterControllerImpl implements MasterControllerInterface {

    /** The width of the bank account window. */
    private static final int WINDOW_WIDTH = 900;
    /** The height of the bank account window. */
    private static final int WINDOW_HEIGHT = 600;

    private static final String CARD_NUMBER_TEST = "1234123412341234";
    private static final String USER_TEST = "User";
    private static final String CVV_TEST = "123";
    private static final String PIN_TEST = "12345";
    private static final LocalDate EXPIRY_DATE_TEST = LocalDate.of(2030, 1, 1);
    /*private static final BigDecimal CREDIT_LIMIT_TEST = new BigDecimal(10_000);*/

    /*This field is just temporary until the controller for debitCard is made, at which point it should be
    substituted by that field*/
    private final DebitCard debitCard;

    /*This field is just temporary until the controller for the prepaidCards is made, at which point it should be
    substituted by that field*/
    private final List<PrepaidCard> prepaidCards;

    /* this one is temporarily commented because we cannot use it yet
    private final CreditCardControllerInterface creditCardController;*/
    private final BankAccountControllerInterface bankAccountController;

    /**
     * This is the constructor for the master controller.
     */
    public MasterControllerImpl() {
        /*this.creditCardController = new CreditCardControllerImpl(
            new CreditCard(
                CARD_NUMBER_TEST,
                USER_TEST,
                EXPIRY_DATE_TEST,
                CVV_TEST,
                PIN_TEST,
                CREDIT_LIMIT_TEST,
                BigDecimal.ONE
            )
        );*/
        this.bankAccountController = new BankAccountControllerImpl(
            new BankAccountImpl(
                "IT00A0000000000000000000000",
                USER_TEST
            )
        );
        this.debitCard = new DebitCard(
            CARD_NUMBER_TEST,
            USER_TEST,
            EXPIRY_DATE_TEST,
            CVV_TEST,
            PIN_TEST
        );
        this.prepaidCards = new ArrayList<>();
        this.prepaidCards.add(
            new PrepaidCard(
                CARD_NUMBER_TEST,
                USER_TEST,
                EXPIRY_DATE_TEST,
                CVV_TEST,
                PIN_TEST
            )
        );
    }

    /**
     * This method is the getter for the list of prepaid cards.
     * 
     * @return an immodifyable copy of the PrepaidCards list.
     */
    @Override
    public List<PrepaidCard> getPrepaidCards() {
        return List.copyOf(prepaidCards);
    }

    /**
     * This method is used to get a specific Prepaidcard, chosen by its card number.
     * 
     * @param cardNumber a string containing the number of the chosen card.
     * @return the chosen prepaid card.
     */
    @Override
    public PrepaidCard getSinglePrepaidCard(final String cardNumber) {
        for (final PrepaidCard card : this.prepaidCards) {
            if (card.getCardNumber().equals(cardNumber)) {
                return card;
            }
        }
        throw new IllegalArgumentException("No card registered with that number");
    }

    /**
     * This method is the getter for the debit card of the user.
     *
     * @return the debit card created after the login.
     */
    @Override
    public DebitCard getDebitCard() {
        return this.debitCard;
    }

    /**
     * This method is used to open the bankAccountView.
     * Similar methods will need to be created for every other view once they are created.
     * These methods will also be used by the views to switch between them.
     */
    @Override
    public void openBankAccountView() {
        final BankAccountView view = new BankAccountView(this, this.bankAccountController);
        view.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        view.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        view.setLocationRelativeTo(null);
        view.setVisible(true);
    }

    /*
    @Override
    public boolean login(final String username, final String password, final boolean test) {

        if (test) {
            final BankAccountInterface bankAccount = new BankAccountImpl("IT60X0542811101000000123456", "user");
            this.debitCard = new DebitCard(
                "4000123412341234",
                "user",
                LocalDate.now().plusYears(CARD_VALIDITY_YEARS),
                "132",
                "12345"
            );
            final BankAccountView view = new BankAccountView(this, new BankAccountControllerImpl(bankAccount));
            view.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            view.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
            view.setLocationRelativeTo(null);
            view.setVisible(true);
            return true;
        } else if (!TEST_USERNAME.equals(username) || !TEST_PASSWORD.equals(password)) {
            return true;
        } else {
            return false;
        }
    }*/
}
