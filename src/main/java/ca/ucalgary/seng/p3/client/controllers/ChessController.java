package ca.ucalgary.seng.p3.client.controllers;

import javafx.fxml.FXML;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.shape.Circle;


public class ChessController {

    @FXML
    private Label bishopsTaken;

    @FXML
    private Label bishopsTaken1;

    @FXML
    public GridPane board;

    @FXML
    private Label castlesTaken;

    @FXML
    private Label castlesTaken1;

    @FXML
    private TextArea chat_Area;

    @FXML
    private TextField chat_Type_Field;

    @FXML
    private Button exitButton1;

    @FXML
    private Label kingTaken;

    @FXML
    private Label kingTaken1;

    @FXML
    private Label knightsTaken;

    @FXML
    private Label knightsTaken1;

    @FXML
    private Label opponent_Name;

    @FXML
    private ImageView opponent_Profile_pic;

    @FXML
    private Label pawnsTaken;

    @FXML
    private Label pawnsTaken1;

    @FXML
    private Label queensTaken;

    @FXML
    private Label queensTaken1;

    @FXML
    private Button send_Button;

    @FXML
    private Label timer;

    @FXML
    private Label turnLabel1;

    boolean turnIndicator = true;

    @FXML
    public void initialize() {
        board.setGridLinesVisible(true);
        if (chat_Area != null) {
            chat_Area.setEditable(false);
        }

//        player2Name.setText("PLAYER 2");
        timer.setText("10:00");
        updateTurnIndicator();
    }


    private void updateTurnIndicator() {
        if (!turnIndicator){
            turnIndicator = true;
            turnLabel1.setText("YOUR TURN");

        } else {
            turnIndicator = false;
            turnLabel1.setText("THEIR TURN");
        }
    }

    private void startingBoard() {

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                boardTile(board,col,row).setId("button" + col + row);
            }
        }
    }

    private void piecesCaptured(){


    }

    private Node boardTile(GridPane chessBoard, int col, int row) {
        for (Node node : chessBoard.getChildren()) {
            if (GridPane.getColumnIndex(node) == col && GridPane.getRowIndex(node) == row) {
                return node;
            }
        }
        return null;
    }

    private void updateBoard(){

    }


    @FXML
    void input_Into_Chat(KeyEvent event) {

    }

    @FXML
    void handleExit() {
        PageNavigator.navigateTo("startgame_chess" );
    }

}
