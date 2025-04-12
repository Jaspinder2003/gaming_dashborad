package ca.ucalgary.seng.p3.client.controllers;

import ca.ucalgary.seng.p3.client.gamelogic.tictactoe.GameRunnerGui;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.Border;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class TicTacToeController {

    @FXML private Label turnLabel;  // Displays "PLAYER X's turn" or "PLAYER O's turn"
    @FXML private Button exitButton;
    @FXML private Button sendButton;
    @FXML private TextField chatTextField;
    @FXML private TextArea chatArea;
    @FXML private Button btn00, btn01, btn02, btn10, btn11, btn12, btn20, btn21, btn22;

    // New FXML elements for visually indicating the active player
    @FXML private Circle playerXIcon;   // e.g., fill with light red; stroke will indicate active status
    @FXML private Circle playerOIcon;   // e.g., fill with light blue; stroke will indicate active status
    @FXML private Label playerXName;    // Label for Player X
    @FXML private Label playerOName;    // Label for Player O

    // Instance of the game logic engine.
    private GameRunnerGui gameRunnerGui;
    // Map to associate each button with a board cell number (1 to 9)
    private Map<Button, Integer> buttonMapping = new HashMap<>();

    @FXML
    private void initialize() {
        // Map buttons based on the 3x3 board.
        buttonMapping.put(btn00, 1);
        buttonMapping.put(btn01, 2);
        buttonMapping.put(btn02, 3);
        buttonMapping.put(btn10, 4);
        buttonMapping.put(btn11, 5);
        buttonMapping.put(btn12, 6);
        buttonMapping.put(btn20, 7);
        buttonMapping.put(btn21, 8);
        buttonMapping.put(btn22, 9);

        clearBoardUI();

        // Initialize game logic.
        // Here "x" represents Player X (red) and "o" represents Player O (blue).
        gameRunnerGui = new GameRunnerGui("x");

        // Optionally set player names if needed.
        if (playerXName != null) {
            playerXName.setText("PLAYER X");
        }
        if (playerOName != null) {
            playerOName.setText("PLAYER O");
        }

        // Update the turn indicator (both the turn label and the visual highlight).
        updateTurnIndicator();

        if (chatArea != null) {
            chatArea.setEditable(false);
        }
    }

    // Clears the board buttons.
    private void clearBoardUI() {
        btn00.setText("");
        btn01.setText("");
        btn02.setText("");
        btn10.setText("");
        btn11.setText("");
        btn12.setText("");
        btn20.setText("");
        btn21.setText("");
        btn22.setText("");
    }

    // Handles a cell click.
    @FXML
    private void handleCellClick(ActionEvent event) {
        Button clickedButton = (Button) event.getSource();
        Integer cellNumber = buttonMapping.get(clickedButton);
        if (cellNumber == null) return;

        if (gameRunnerGui.isGameOver()) return;

        // Apply the move via game logic.
        gameRunnerGui.makeMove(cellNumber);

        // Update board and turn indicator.
        updateBoardUI();
        updateTurnIndicator();

        // If game over, display the outcome and disable the board.
        if (gameRunnerGui.isGameOver()) {
            String winner = gameRunnerGui.getWinnerMarker();
            if (winner != null) {
                showPopup("Player " + winner + " wins!");
            } else {
                showPopup("It's a draw!");
            }
            disableBoard();
        }
    }

    // Refreshes the board.
    private void updateBoardUI() {
        String[][] board = gameRunnerGui.getBoard();
        updateButton(btn00, board[0][0], "1");
        updateButton(btn01, board[0][1], "2");
        updateButton(btn02, board[0][2], "3");
        updateButton(btn10, board[1][0], "4");
        updateButton(btn11, board[1][1], "5");
        updateButton(btn12, board[1][2], "6");
        updateButton(btn20, board[2][0], "7");
        updateButton(btn21, board[2][1], "8");
        updateButton(btn22, board[2][2], "9");
    }

    // Overloaded updateBoardUI if board data is passed.
    private void updateBoardUI(String[][] board) {
        updateButton(btn00, board[0][0], "1");
        updateButton(btn01, board[0][1], "2");
        updateButton(btn02, board[0][2], "3");
        updateButton(btn10, board[1][0], "4");
        updateButton(btn11, board[1][1], "5");
        updateButton(btn12, board[1][2], "6");
        updateButton(btn20, board[2][0], "7");
        updateButton(btn21, board[2][1], "8");
        updateButton(btn22, board[2][2], "9");
    }

    // Helper to update a button's text and color.
    // If the cell is empty (matches its default), clear it.
    // Otherwise, if it shows "X", set the text to red; if "O", blue.
    private void updateButton(Button btn, String value, String defaultValue) {
        if (value.equals(defaultValue)) {
            btn.setText("");
            btn.setFont(new Font(100));
            btn.setTextFill(Color.BLACK);
            btn.setBackground(Background.EMPTY);
            btn.setBorder(Border.EMPTY);
            btn.setAlignment(Pos.CENTER);
        } else {
            btn.setText(value);
            btn.setFont(new Font(100));
            btn.setBackground(Background.EMPTY);
            btn.setBorder(Border.EMPTY);
            btn.setAlignment(Pos.CENTER);
            if (value.equalsIgnoreCase("X")) {
                btn.setTextFill(Color.RED);
            } else if (value.equalsIgnoreCase("O")) {
                btn.setTextFill(Color.BLUE);
            } else {
                btn.setTextFill(Color.BLACK);
            }
        }
    }

    // Updates the turn indicator.
    // Sets the turn label to "PLAYER X's turn" or "PLAYER O's turn" and highlights the corresponding icon.
    /*private void updateTurnIndicator() {
        String currentMarker = gameRunnerGui.getCurrentPlayerMarker();
        if (currentMarker.equalsIgnoreCase("x")) {
            turnLabel.setText("PLAYER X's turn");
            if (playerXIcon != null) {
                playerXIcon.setStroke(Color.BLACK); // highlight active player's icon
            }
            if (playerOIcon != null) {
                playerOIcon.setStroke(null);
            }
        } else {
            turnLabel.setText("PLAYER O's turn");
            if (playerOIcon != null) {
                playerOIcon.setStroke(Color.BLACK);
            }
            if (playerXIcon != null) {
                playerXIcon.setStroke(null);
            }
        }
    }
*/
    private void updateTurnIndicator() {
        String currentMarker = gameRunnerGui.getCurrentPlayerMarker();
        if (currentMarker.equalsIgnoreCase("x")) {
            turnLabel.setText("PLAYER X's turn");

            // For the active player's icon (Player X), apply a modest red glow.
            if (playerXIcon != null) {
                DropShadow activeEffect = new DropShadow();
                activeEffect.setRadius(10);        // Reduced radius
                activeEffect.setSpread(0.3);         // Reduced spread
                activeEffect.setColor(Color.RED);
                playerXIcon.setEffect(activeEffect);
            }
            // For the inactive player's icon (Player O), use a very subtle grey effect.
            if (playerOIcon != null) {
                DropShadow inactiveEffect = new DropShadow();
                inactiveEffect.setRadius(3);         // Small radius
                inactiveEffect.setSpread(0.1);         // Small spread
                inactiveEffect.setColor(Color.GREY);
                playerOIcon.setEffect(inactiveEffect);
            }
        } else {
            turnLabel.setText("PLAYER O's turn");

            // For the active player's icon (Player O), apply a modest blue glow.
            if (playerOIcon != null) {
                DropShadow activeEffect = new DropShadow();
                activeEffect.setRadius(10);
                activeEffect.setSpread(0.3);
                activeEffect.setColor(Color.BLUE);
                playerOIcon.setEffect(activeEffect);
            }
            // For the inactive player's icon (Player X), apply a subtle grey effect.
            if (playerXIcon != null) {
                DropShadow inactiveEffect = new DropShadow();
                inactiveEffect.setRadius(3);
                inactiveEffect.setSpread(0.1);
                inactiveEffect.setColor(Color.GREY);
                playerXIcon.setEffect(inactiveEffect);
            }
        }
    }

    // Disables all board buttons.
    private void disableBoard() {
        btn00.setDisable(true);
        btn01.setDisable(true);
        btn02.setDisable(true);
        btn10.setDisable(true);
        btn11.setDisable(true);
        btn12.setDisable(true);
        btn20.setDisable(true);
        btn21.setDisable(true);
        btn22.setDisable(true);
    }

    // Displays a simple popup message.
    private void showPopup(String message) {
        Stage popupStage = new Stage();
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.setTitle("Game Over");

        Label popupLabel = new Label(message);
        popupLabel.setStyle("-fx-font-size: 16; -fx-padding: 20;");
        StackPane popupRoot = new StackPane(popupLabel);
        Scene popupScene = new Scene(popupRoot, 350, 100);
        popupStage.setScene(popupScene);
        popupStage.show();
    }

    // Handles the exit button with a confirmation popup.
    @FXML
    private void handleExit(ActionEvent event) {
        Alert confirmAlert = new Alert(AlertType.CONFIRMATION);
        confirmAlert.setTitle("Exit Game");
        confirmAlert.setHeaderText(null);
        confirmAlert.setContentText("Are you sure you want to exit Tic Tac Toe?");

        ButtonType yesButton = new ButtonType("Yes");
        ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmAlert.getButtonTypes().setAll(yesButton, noButton);

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == yesButton) {
            PageNavigator.navigateTo("startgame_tictactoe");
        } else {
            confirmAlert.close();
        }
    }

    // Handles sending a chat message.
    @FXML
    private void handleSend(ActionEvent event) {
        String message = chatTextField.getText();
        if (message != null && !message.trim().isEmpty()) {
            chatArea.appendText("Me: " + message + "\n");
            chatTextField.clear();
        }
    }

    // updateGUI() is called by the game logic (for example, after a remote move)
    // and updates the board, turn indicator, and game over status on the JavaFX Application Thread.
    public void updateGUI() {
        Platform.runLater(() -> {
            String[][] board = gameRunnerGui.getBoard();
            updateBoardUI(board);

            String currentMarker = gameRunnerGui.getCurrentPlayerMarker();
            if (currentMarker.equalsIgnoreCase("x")) {
                turnLabel.setText("PLAYER X's turn");
            } else {
                turnLabel.setText("PLAYER O's turn");
            }

            if (gameRunnerGui.isGameOver()) {
                String winner = gameRunnerGui.getWinnerMarker();
                if (winner != null) {
                    showPopup("Player " + winner + " wins!");
                } else {
                    showPopup("It's a draw!");
                }
                disableBoard();
            }
        });
    }
}
