
package ca.ucalgary.seng.p3.client.controllers;

import ca.ucalgary.seng.p3.client.network.NetworkAuthClient;
import ca.ucalgary.seng.p3.server.AccountRegistrationCSV;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;

import java.io.IOException;
import java.util.Map;

public class SignUpController {

    @FXML
    private Text errorMessage;

    @FXML
    private TextField usernameInput, emailInput;

    @FXML
    private PasswordField passwordInput, passwordInput1;

    @FXML
    private TextField passwordVisibleField = new TextField();
    @FXML
    private TextField passwordVisibleField1 = new TextField();
    @FXML
    private Button visibilityToggle = new Button();
    @FXML
    private Button visibilityToggle1 = new Button();

    private String password;
    private String confirmedPassword;
    private String username;
    private String email;
    private boolean credentialsValid;
    StringBuilder errorText;
    private static Map<String, String[]> accounts;

    public void initialize() {
        usernameInput.setPromptText("Username");
        emailInput.setPromptText("Email");
        passwordInput.setPromptText("Password");
        passwordInput1.setPromptText("Confirm Password");
        passwordVisibleField.setPromptText("Password");
        passwordVisibleField1.setPromptText("Confirm Password");

        passwordInput.textProperty().addListener((observable, oldValue, newValue) -> {
            if (passwordVisibleField.isVisible()) {
                passwordVisibleField.setText(newValue);
            }
        });
        passwordInput1.textProperty().addListener((observable, oldValue, newValue) -> {
            if (passwordVisibleField1.isVisible()) {
                passwordVisibleField1.setText(newValue);
            }
        });
        passwordVisibleField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!passwordInput.isVisible()) {
                passwordInput.setText(newValue);
            }
        });
        passwordVisibleField1.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!passwordInput1.isVisible()) {
                passwordInput1.setText(newValue);
            }
        });
    }

    @FXML
    private void handleVisibilityToggleEnter() {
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
    private void handleVisibilityToggleExit() {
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
    private void handleVisibilityToggle1Enter() {
        ImageView eyeOpen = new ImageView(new Image(getClass().getResourceAsStream("/icons/seePassword.png")));
        visibilityToggle1.setGraphic(eyeOpen);
        eyeOpen.setFitHeight(20);
        eyeOpen.setFitWidth(20);

        passwordVisibleField1.setText(passwordInput1.getText());
        passwordVisibleField1.setVisible(true);
        passwordVisibleField1.setManaged(true);
        passwordInput1.setVisible(false);
    }

    @FXML
    private void handleVisibilityToggle1Exit() {
        ImageView eyeClosed = new ImageView(new Image(getClass().getResourceAsStream("/icons/hidePassword.png")));
        visibilityToggle1.setGraphic(eyeClosed);
        eyeClosed.setFitHeight(20);
        eyeClosed.setFitWidth(20);

        passwordInput1.setText(passwordVisibleField1.getText());
        passwordVisibleField1.setVisible(false);
        passwordVisibleField1.setManaged(false);
        passwordInput1.setVisible(true);
    }

    public void handleHomeButton() {
        PageNavigator.navigateTo("landing");
    }

    public void handleAboutButton() {
        PageNavigator.navigateTo("about");
    }

    @FXML
    public void handleSignUpButton() {
        String username = usernameInput.getText();
        String email = emailInput.getText();
        String password = passwordInput.getText();
        String confirmPassword = passwordInput1.getText();

        if (!password.equals(confirmPassword)) {
            errorMessage.setText("Passwords do not match.");
            return;
        }

        NetworkAuthClient.AuthResult result =
                NetworkAuthClient.signUp(username, email, password);

        if (result.isSuccess()) {
            errorMessage.setText("Sign up successful!");
            PageNavigator.navigateTo("logIn");
        } else {
            errorMessage.setText("Error: " + result.getMessage());
        }
    }

    public void handleLogInLink() {
        PageNavigator.navigateTo("logIn");
    }

    private boolean passwordConfirmation() {
        setSecondPassword();
        setPassword();

        boolean validPassword = AccountRegistrationCSV.isProperPassword(password);
        boolean passwordsMatch = password.equals(confirmedPassword);

        if (validPassword && !passwordsMatch) {
            highlightError(passwordInput1, passwordVisibleField1);
            errorText.append(" Passwords do not match.");
            credentialsValid = false;
        } else if (!validPassword) {
            highlightError(passwordInput, passwordVisibleField);
            errorText.append(" Password must include at least 8 characters, 1 number, 1 capital letter, and no spaces");
            credentialsValid = false;
        } else {
            resetBorderStyle(passwordInput, passwordInput1, passwordVisibleField, passwordVisibleField1);
        }
        return credentialsValid;
    }

    private boolean emailConfirmation() {
        setEmail();
        boolean validEmail = AccountRegistrationCSV.isValidEmail(email);

        if (email.isEmpty()) {
            highlightError(emailInput);
            errorText.append(" Missing Email.");
            credentialsValid = false;
        } else if (!validEmail) {
            highlightError(emailInput);
            errorText.append(" Invalid Email.");
            credentialsValid = false;
        } else {
            resetBorderStyle(emailInput);
        }

        return credentialsValid;
    }

    private boolean usernameConfirmation() {
        setUsername();
        boolean validUsername = !accounts.containsKey(username);

        if (username.isEmpty()) {
            highlightError(usernameInput);
            errorText.append(" Missing Username.");
            credentialsValid = false;
        } else if (!validUsername) {
            highlightError(usernameInput);
            errorText.append("Username already exists");
            credentialsValid = false;
        } else {
            resetBorderStyle(usernameInput);
        }
        return credentialsValid;
    }

    private void setUsername() {
        username = usernameInput.getText();
    }

    private void setEmail() {
        email = emailInput.getText();
    }

    private void setPassword() {
        password = passwordInput.getText();
    }

    private void setSecondPassword() {
        confirmedPassword = passwordInput1.getText();
    }

    private void resetBorderStyle(TextField... fields) {
        for (TextField field : fields) {
            field.setStyle("-fx-border-color: transparent");
        }
    }

    private void highlightError(TextField... fields) {
        for (TextField field : fields) {
            field.setStyle("-fx-border-color: red");
        }
    }
}
