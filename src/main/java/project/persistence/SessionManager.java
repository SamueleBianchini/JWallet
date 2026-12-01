package project.persistence;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

import project.model.AppState;
import project.model.BankAccountImpl;
import project.model.card.CreditCard;
import project.model.card.DebitCard;

/**
 * Loads the user data when the app starts and saves it when the app closes.
 * On the first start there is no saved file, so it creates a new account with new cards.
 */
public final class SessionManager {

    /** The save file, in the user's home folder (the jar itself cannot be written). */
    private static final String DEFAULT_FILE =
        System.getProperty("user.home") + File.separator + ".jwallet" + File.separator + "state.json";

    private static final String HOLDER = "user";
    private static final String IBAN = "IT60X0542811101000000123456";
    private static final int CARD_VALIDITY_YEARS = 5;
    private static final BigDecimal CREDIT_LIMIT = new BigDecimal("1500");
    private static final BigDecimal CREDIT_RATE = new BigDecimal("5");

    private final PersistenceManager<AppState> storage;

    /**
     * Creates a session manager that uses the default save file.
     */
    public SessionManager() {
        this(DEFAULT_FILE);
    }

    /**
     * Creates a session manager that uses the given save file.
     *
     * @param filePath the path of the save file.
     */
    public SessionManager(final String filePath) {
        this.storage = new GsonPersistenceManager(filePath);
    }

    /**
     * Loads the saved data, or creates new data if nothing was saved yet.
     *
     * @return the user data.
     * @throws IOException if the save file cannot be read.
     */
    public AppState load() throws IOException {
        return storage.load().orElseGet(SessionManager::createDefaultState);
    }

    /**
     * Saves the user data.
     *
     * @param state the data to save.
     * @throws IOException if the save file cannot be written.
     */
    public void save(final AppState state) throws IOException {
        storage.save(state);
    }

    /**
     * Creates the data of a new user: an empty bank account, a debit card and a credit card.
     *
     * @return the data of the new user.
     */
    private static AppState createDefaultState() {
        final LocalDate expiry = LocalDate.now().plusYears(CARD_VALIDITY_YEARS);
        return new AppState(
            new BankAccountImpl(IBAN, HOLDER),
            new DebitCard("4000123412341234", HOLDER, expiry, "132", "12345"),
            new CreditCard("5100123412341234", HOLDER, expiry, "456", "12345", CREDIT_LIMIT, CREDIT_RATE),
            new ArrayList<>()
        );
    }
}
