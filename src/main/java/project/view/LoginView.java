package project.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import project.controller.LoginControllerInterface;
import project.utility.DialogUtils;
import project.utility.InputValidator;

/**
 * This class is the view for the login part of the project.
 * It should be called by the main at the start of the application, display
 * a prompt with username and password, and then use the MasterController to
 * verify the username and password.
 */
public final class LoginView extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final int FIELD_COLUMNS = 30;

    private final transient LoginControllerInterface loginController;

    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JButton loginButton;
    private final JButton testButton;

    /**
     * This is the constructor for the LoginView.
     *
     * @param loginController the loginController this class will use to verify the login.
     */
    public LoginView(final LoginControllerInterface loginController) {
        super("JWallet - Login");

        /* Input validation */

        InputValidator.checkArgument(loginController, p -> true, "Master controller");

        /* Actual constructor */

        this.loginController = loginController;

        this.usernameField = DialogUtils.createTextField();
        this.passwordField = new JPasswordField(FIELD_COLUMNS);
        this.loginButton = new JButton("Login");
        this.testButton = new JButton("Test with a new account");

        final JPanel formPanel = DialogUtils.createFormPanel();
        DialogUtils.addField(formPanel, "Username", this.usernameField, 0);
        DialogUtils.addField(formPanel, "Password", this.passwordField, 1);

        final JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonsPanel.add(this.loginButton);
        buttonsPanel.add(this.testButton);

        this.loginButton.addActionListener(event -> this.attemptLogin());
        this.testButton.addActionListener(event -> this.testStart());

        this.setLayout(new BorderLayout());
        this.add(formPanel, BorderLayout.CENTER);
        this.add(buttonsPanel, BorderLayout.SOUTH);

        this.getRootPane().setDefaultButton(this.loginButton);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setResizable(false);
        this.pack();
        this.setLocationRelativeTo(null);
    }

    /**
     * This method is used by the login button to ask the masterController to verify
     * the username and password. If they are correct the masterController opens the
     * BankAccountView and this window is closed, otherwise
     * an error message is shown and the password field is cleared.
     */
    private void attemptLogin() {
        final String username = this.usernameField.getText().trim();
        final String password = new String(this.passwordField.getPassword());

        if (this.loginController.login(username, password)) {
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Wrong username or password",
                "Login failed",
                JOptionPane.ERROR_MESSAGE
            );
            this.passwordField.setText("");
        }
    }

    /**
     * This method is used to start the application with an empty memory to test the creation part of the application.
     */
    private void testStart() {
        if (this.loginController.start()) {
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Internal error while starting the application",
                "Login failed",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
