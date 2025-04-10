package ca.ucalgary.seng.p3.client.controllers;

import ca.ucalgary.seng.p3.server.gamelogic.go.Board;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Circle;

import java.util.concurrent.atomic.AtomicInteger;

public class GoController {

    public Label turnLabel;
    public Label surrenderLabel;
    public Label passLabel;

    public GridPane board;
    public Label invalidLabel;
    Board boardGo = new Board();
    int player1Color = 1;
    int player2Color = 2;
    AtomicInteger currentPlayer = new AtomicInteger();
    @FXML
    public void initialize() {
        board.setGridLinesVisible(true);
        boardGo.initialize(null);

        currentPlayer.set(player1Color);
        createBoard();
        passLabel.setOnMouseClicked(e -> {
            boardGo.passTurn();
            if (currentPlayer.get() == player1Color) {
                currentPlayer.set(player2Color);
                turnLabel.setText("Other's turn");
            } else {
                currentPlayer.set(player1Color);
                turnLabel.setText("Your turn");
            }
            checkState();
        });
        surrenderLabel.setOnMouseClicked(e -> {
            if (currentPlayer.get() == player1Color) {
                boardGo.surrender(currentPlayer.get());
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Surrendered");
                alert.setHeaderText("You surrendered");
                alert.setContentText("Point goes here");
                alert.setOnCloseRequest(ev -> PageNavigator.navigateTo("startgame_go"));
                alert.show();
            }
        });
    }

    public void createBoard() {
        Button[] btns = new Button[board.getRowCount() * board.getColumnCount()];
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
                    Board.MoveResult res = boardGo.placeStone(finalI,finalJ, currentPlayer.get());
                    invalidLabel.setVisible(!res.success);
                    if(res.success) {
                        for (int[] coord : res.cleared) {
                            Button clear = btns[coord[0] * board.getRowCount() + coord[1]];
                            clear.setGraphic(null);
                        }
                        Paint color;
                        if (currentPlayer.get() == player1Color) {
                            color = new Color(0,0,0,1);
                            currentPlayer.set(player2Color);
                            turnLabel.setText("Other's turn");
                        } else {
                            color = new Color(1,1,1,1);
                            currentPlayer.set(player1Color);
                            turnLabel.setText("Your turn");
                        }
                        b.setGraphic(new Circle(7, color));
                    } else {

                    }
                    checkState();
                });
                board.add(b, i,j);
            }
        }
    }

    private void checkState() {
        int state = boardGo.checkState();
        if(state!=0){ // there is a winner
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(state==1?"VICTORY":"LOSS");
            alert.setHeaderText(state==1?"YOU WIN IT!":"TRY AGAIN NEXT TIME!");

            alert.setOnCloseRequest(ev -> PageNavigator.navigateTo("startgame_go"));
            alert.show();
        }
    }

    public void handleCellClick(ActionEvent actionEvent) {
    }

    public void handleExit(ActionEvent actionEvent) {
        PageNavigator.navigateTo("startgame_go");
    }

    public void handleSend(ActionEvent actionEvent) {
    }

}
