package ca.ucalgary.seng.p3.client.controllers;

import ca.ucalgary.seng.p3.client.network.NetworkAuthClient;
import ca.ucalgary.seng.p3.server.authentication.UserLogout;
import ca.ucalgary.seng.p3.server.authentication.UserLogin;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import java.io.IOException;
import javafx.scene.input.MouseEvent;

public class LogInController {

    @FXML
    private Text errorMessage;
    @FXML
    private TextField usernameInput;
    @FXML
    private PasswordField passwordInput;
    @FXML
    private TextField passwordVisibleField;
    @FXML
    private Button visibilityToggle;

    private String password;
    private static String username;

    public static void performLogout() {
    }

    @FXML
    private void handleVisibilityToggleEnter(MouseEvent event) {
        System.out.println("[CLIENT] Mouse entered password toggle area.");
        ImageView eyeOpen = new ImageView(new Image(getClass().getResourceAsStream("/icons/seePassword.png")));
        visibilityToggle.setGraphic(eyeOpen);
        eyeOpen.setFitHeight(20);
        eyeOpen.setFitWidth(20);

        passwordVisibleField.setText(passwordInput.getText());
        passwordVisibleField.setVisible(true);
        passwordVisibleField.setManaged(true);
        passwordInput.setVisible(false);
    }

    @FXML
    public void handleResetCredentialsLink() {
        PageNavigator.navigateTo("resetCredentials");
    }

    @FXML
    public void handleSignUpLink() {
        PageNavigator.navigateTo("signUp");
    }

    @FXML
    private void handleVisibilityToggleExit(MouseEvent event) {
        System.out.println("[CLIENT] Mouse exited password toggle area.");
        ImageView eyeClosed = new ImageView(new Image(getClass().getResourceAsStream("/icons/hidePassword.png")));
        visibilityToggle.setGraphic(eyeClosed);
        eyeClosed.setFitHeight(20);
        eyeClosed.setFitWidth(20);

        passwordInput.setText(passwordVisibleField.getText());
        passwordVisibleField.setVisible(false);
        passwordVisibleField.setManaged(false);
        passwordInput.setVisible(true);
    }

    @FXML
    public void handleGuestLogInButton() {
        username = UserLogin.guestLogin();
        PageNavigator.navigateTo("home");
    }

    @FXML
    public void handleAboutButton() {
        PageNavigator.navigateTo("about");
    }

    @FXML
    public void handleHomeButton() {
        PageNavigator.navigateTo("landing");
    }

    @FXML
    public void handleLogInButton() throws IOException {
        System.out.println("[CLIENT] Log in button has been clicked now sending request to server to check");
        setUsername();
        setPassword();

        if (UserLogout.getSessionUsers().contains(username)) {
            errorMessage.setText("User is already logged in.");
            return;
        }

        NetworkAuthClient.AuthResult result = NetworkAuthClient.authenticate(username, password);

        if (username.isEmpty()) {
            errorMessage.setText("Enter Username.");
        } else if (!result.isSuccess() && result.getMessage().contains("does not exist")) {
            errorMessage.setText("Account does not exist.");
        } else {
            if (result.isSuccess()) {
                UserLogin.saveSession(username);
                new CurrentUser(username);
                PageNavigator.navigateTo("home");
            } else {
                if (result.getMessage().contains("locked")) {
                    errorMessage.setText(result.getMessage());
                } else {
                    errorMessage.setText(result.getMessage());
                    System.out.println("Login failed: " + result.getMessage());
                }
                highlightError(usernameInput, passwordInput);
            }
        }
    }

    public static String getCurrentUsername() {
        return username;
    }

    private void setUsername() {
        username = usernameInput.getText();
    }

    private void setPassword() {
        password = passwordInput.getText();
    }

    private void highlightError(TextField... fields) {
        for (TextField field : fields) {
            field.setStyle("-fx-border-color: red");
        }
    }
}
