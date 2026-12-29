package project;

import javax.swing.SwingUtilities;

import project.controller.LoginControllerInterface;
import project.controller.LoginControllerImpl;
import project.view.LoginView;

/**
 * This class is the main of the project.
 * It should prepare the environment and then call the ControllerMaster and start the login GUI.
 */
public final class Main {

    /**
     * This constructor is private and empty because this class only contains the main method.
     */
    private Main() {

    }

    /**
     * This method is the entry point of the application.
     * It creates the MasterController and then opens the login GUI, passing the controller to it.
     *
     * @param args the arguments of the command line, which are not used.
     */
    public static void main(final String[] args) {
        SwingUtilities.invokeLater(() -> {
            final LoginControllerInterface controller = new LoginControllerImpl("user", "password");
            new LoginView(controller).setVisible(true);
        });
    }
}
