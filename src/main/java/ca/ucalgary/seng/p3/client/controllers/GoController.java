package ca.ucalgary.seng.p3.client.controllers;

import ca.ucalgary.seng.p3.server.gamelogic.go.Board;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Circle;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class GoController {

    public Label turnLabel;
    public Label surrenderLabel;
    public Label passLabel;

    public GridPane board;
    public Label invalidLabel;
    Board boardGo = new Board();
    AtomicInteger currentPlayer = new AtomicInteger();
    Button[] btns;
    @FXML
    public void initialize() {
        board.setGridLinesVisible(true);
        boardGo.initialize(null);
        btns = new Button[board.getRowCount() * board.getColumnCount()];
        currentPlayer.set(1);
        createBoard();
        passLabel.setOnMouseClicked(e -> {
            boardGo.passTurn();
        });
        surrenderLabel.setOnMouseClicked(e -> {
            boardGo.surrender(currentPlayer.get());
        });
    }

    public void createBoard() {
        for(int i = 0; i < board.getRowCount(); i++){
            for(int j = 0; j < board.getColumnCount(); j++){
                Button b = new Button();
                b.setMaxWidth(Double.MAX_VALUE);
                b.setMaxHeight(Double.MAX_VALUE);
                b.setStyle("-fx-background-color:rgba(0,0,0,0); ");
                int finalI = i;
                int finalJ = j;
                btns[i * board.getRowCount() + j] = b;
                b.setOnAction((ActionEvent e) -> {
                    boardGo.placeStone(finalI,finalJ, currentPlayer.get());
                });
                board.add(b, i,j);
            }
        }
    }

    public void updateMove(Board.MoveResult res) {
        Platform.runLater(() -> {
            invalidLabel.setVisible(!res.success);
            if(res.success) {
                for (int[] coord : res.cleared) {
                    Button clear = btns[coord[0] * board.getRowCount() + coord[1]];
                    clear.setGraphic(null);
                }
                Button b = btns[res.coord[0] * board.getRowCount() + res.coord[1]];
                Paint color;
                if (res.color == 2) {
                    color = new Color(0,0,0,1);

                } else {
                    color = new Color(1,1,1,1);
                }
                if (currentPlayer.get() == res.color) {
                    turnLabel.setText("Other's turn");
                } else {
                    turnLabel.setText("Your turn");
                }
                b.setGraphic(new Circle(7, color));
            } else {

            }
        });
    }

    // color of the player that pass this turn
    public void updatePassTurn(int color) {
        Platform.runLater(()->{
            if (currentPlayer.get() == color) {
                turnLabel.setText("Other's turn");
            } else {
                turnLabel.setText("Your turn");
            }
        });
    }

    // color of the player that surrender
    public void updateSurrender(int color) {
        Platform.runLater(()->{
            if (currentPlayer.get() == color) {
                surrenderAlert("You");
            } else {
                surrenderAlert("Opponent");
            }
        });
    }

    // color of the victory player
    public void updateFinishGame(int color) {
        Platform.runLater(()->{
            if (currentPlayer.get() == color) {
                endGameAlert("VICTORY", "You made it");
            } else {
                endGameAlert("LOSS", "Try it again");
            }
        });
    }

    private void endGameAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(msg);

        alert.setOnCloseRequest(ev -> PageNavigator.navigateTo("startgame_go"));
        alert.show();
    }

    private void surrenderAlert(String name) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Surrendered");
        alert.setHeaderText(name+" surrendered");
        alert.setContentText("Point goes here");
        alert.setOnCloseRequest(ev -> PageNavigator.navigateTo("startgame_go"));
        alert.show();
    }

    public void handleCellClick(ActionEvent actionEvent) {
    }

    public void handleExit(ActionEvent actionEvent) {
        PageNavigator.navigateTo("startgame_go");
    }

    public void handleSend(ActionEvent actionEvent) {
    }
}
