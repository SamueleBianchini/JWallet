package project.controller;

/**
 * This class is used to check the login of the application and then to initialise the masterController correctly.
 */
public class LoginControllerImpl implements LoginControllerInterface {

    private final String username;
    private final String password;

    /**
     * This constructor is empty because we just need this class to start the application.
     * 
     * @param username the username to check before starting the application.
     * @param password the password to check before starting the application.
     */
    public LoginControllerImpl(final String username, final String password) {
        this.username = username;
        this.password = password;
    }

    /**
     * This method is used to start the application for the user, using the memorised data.
     * 
     * @param user the username to check.
     * @param pwd the password to check.
     * 
     * @return a boolean which is true if the login was successfull and the application started and false otherwise.
     */
    @Override
    public boolean login(final String user, final String pwd) {
        if (username.equals(user) && password.equals(pwd)) {
            /* Here, before creating a new controller, there should be the code to load the memorised data
            and start the application for the user */
            new MasterControllerImpl().openBankAccountView();
            return true;
        } else {
            return false;
        }
    }

    /**
     * This method is used to start the application to test the creation of a new account and without memorising the data.
     * 
     * @return a boolean which is true if the login was successfull and the application started and false otherwise.
     */
    @Override
    public boolean start() {
        new MasterControllerImpl().openBankAccountView();
        return true;
    }
}
