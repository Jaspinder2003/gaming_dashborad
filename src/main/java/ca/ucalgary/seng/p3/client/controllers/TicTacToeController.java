package ca.ucalgary.seng.p3.client.controllers;

import ca.ucalgary.seng.p3.client.games.tictactoe.TicTacToeGame;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ButtonBar;
import java.util.Optional;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.layout.Background;
import javafx.scene.layout.Border;
import javafx.geometry.Pos;

import java.util.HashMap;
import java.util.Map;

public class TicTacToeController {

    @FXML private Label turnLabel;
    @FXML private Button exitButton;
    @FXML private Button sendButton;
    @FXML private TextField chatTextField;
    @FXML private TextArea chatArea;
    @FXML private Button btn00, btn01, btn02, btn10, btn11, btn12, btn20, btn21, btn22;

    // Instance of the game engine
    private TicTacToeGame ticTacToeGame;
    // Map GUI buttons to board cell numbers (1 to 9)
    private Map<Button, Integer> buttonMapping = new HashMap<>();

    @FXML
    private void initialize() {
        // Initialize the mapping based on your naming convention:
        // row 0: cells 1, 2, 3; row 1: cells 4, 5, 6; row 2: cells 7, 8, 9.
        buttonMapping.put(btn00, 1);
        buttonMapping.put(btn01, 2);
        buttonMapping.put(btn02, 3);
        buttonMapping.put(btn10, 4);
        buttonMapping.put(btn11, 5);
        buttonMapping.put(btn12, 6);
        buttonMapping.put(btn20, 7);
        buttonMapping.put(btn21, 8);
        buttonMapping.put(btn22, 9);

        // Clear button texts (they’ll be updated from game state)
        clearBoardUI();

        // Initialize the game engine.
        // Here, we assign "x" to the local player (adjust as needed).
        ticTacToeGame = new TicTacToeGame("x");

        // Update the turn label from game logic
        updateTurnLabel();

        // (Optional) Clear and set up chatArea
        if (chatArea != null) {
            chatArea.setEditable(false);
        }
    }

    // Clears all board button texts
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

    // Handles board cell clicks
    @FXML
    private void handleCellClick(ActionEvent event) {
        // Get the clicked button and its mapped board cell number
        Button clickedButton = (Button) event.getSource();
        Integer cellNumber = buttonMapping.get(clickedButton);
        if (cellNumber == null) return;

        // (Optional) Prevent moves if game is already over
        if (ticTacToeGame.isGameOver()) return;

        // Call game logic to make the move.
        // GameRunnerGui will use the InputGui to validate the move.
        ticTacToeGame.makeMove(cellNumber);

        // Update the board UI to reflect the new state.
        updateBoardUI();

        // Update the turn label from the current player's marker.
        updateTurnLabel();

        // If the game is over, show a popup with the result and disable the board.
        if (ticTacToeGame.isGameOver()) {
            String winner = ticTacToeGame.getWinnerMarker();
            if (winner != null) {
                showPopup("Player " + winner + " wins!");
            } else {
                showPopup("It's a draw!");
            }
            disableBoard();
        }
    }

    // Refreshes the board display by reading the state from the game engine.
    private void updateBoardUI() {
        String[][] board = ticTacToeGame.getBoard();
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

    // Overloaded updateBoardUI() that refreshes the board based on the board data passed to it
    private void updateBoardUI(String[][] board) {
        // Update each board cell by calling updateButton() with the corresponding value from the board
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

    // Helper method to update an individual button.
    // If the cell's value equals its default (i.e. "1", "2", etc.), it is considered empty.
    // Otherwise, it sets the text and style accordingly.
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

            // Set the color based on X or O
            if (value.equalsIgnoreCase("X")) {
                btn.setTextFill(Color.RED);
            } else if (value.equalsIgnoreCase("O")) {
                btn.setTextFill(Color.BLUE);
            } else {
                btn.setTextFill(Color.BLACK);
            }
        }
    }


    // Updates the turn label based on the current player marker from game logic.
    private void updateTurnLabel() {
        String currentMarker = ticTacToeGame.getCurrentPlayerMarker();
        if (currentMarker.equals("x")) {
            turnLabel.setText("YOUR TURN");
        } else {
            turnLabel.setText("OPPONENT'S TURN");
        }
    }


    // Disables all board buttons once the game has ended.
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

    // Handler for the exit button.
    @FXML
    private void handleExit(ActionEvent event) {
        Alert confirmAlert = new Alert(AlertType.CONFIRMATION);
        confirmAlert.setTitle("Exit Game");
        confirmAlert.setHeaderText(null);
        confirmAlert.setContentText("Are you sure you want to exit Tic Tac Toe?");

        // Create Yes and No buttons
        ButtonType yesButton = new ButtonType("Yes");
        ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmAlert.getButtonTypes().setAll(yesButton, noButton);

        // Show the alert and wait for the user's response
        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == yesButton) {
            // User clicked Yes, navigate to the exit page
            PageNavigator.navigateTo("startgame_tictactoe");
        } else {
            // User clicked No, just close the popup (alert will close automatically)
            confirmAlert.close();
        }
    }

    // Handler for the send button in the chat area.
    @FXML
    private void handleSend(ActionEvent event) {
        String message = chatTextField.getText();
        if (message != null && !message.trim().isEmpty()) {
            chatArea.appendText("Me: " + message + "\n");
            chatTextField.clear();
        }
    }

    public void updateGUI() {
        Platform.runLater(() -> {
            // update the board using the current board state from GameRunnerGui
            String[][] board = ticTacToeGame.getBoard();
            updateBoardUI(board);

            // update the turn label based on the current player's marker
            String currentMarker = ticTacToeGame.getCurrentPlayerMarker();
            if (currentMarker.equalsIgnoreCase("x")) {
                turnLabel.setText("YOUR TURN");
            } else {
                turnLabel.setText("OPPONENT'S TURN");
            }

            // check if the game is over and if so display a result popup and disable the board
            if (ticTacToeGame.isGameOver()) {
                String winner = ticTacToeGame.getWinnerMarker();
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