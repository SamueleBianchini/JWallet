package project.controller;

/**
 * This class is used to check the login of the application and then to initialise the masterController correctly.
 */
public interface LoginControllerInterface {

    /**
     * This method is used to start the application for the user, using the memorised data.
     * 
     * @param user the username to check.
     * @param pwd the password to check.
     * 
     * @return a boolean which is true if the login was successfull and the application started and false otherwise.
     */
    boolean login(String user, String pwd);

    /**
     * This method is used to start the application to test the creation of a new account and without memorising the data.
     * 
     * @return a boolean which is true if the login was successfull and the application started and false otherwise.
     */
    boolean start();
}
