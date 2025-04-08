package ca.ucalgary.seng.p3.client.controllers;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import java.util.Objects;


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

        startingBoard();
//        player2Name.setText("PLAYER 2");
        timer.setText("10:00");
    }

//*
    private void updateTurnIndicator() {
        if (!turnIndicator) {
            turnIndicator = true;
            turnLabel1.setText("YOUR TURN");
        } else {
            turnIndicator = false;
            turnLabel1.setText("THEIR TURN");
        }
    }

    private void startingBoard() {

        // Initialize the board
        Boolean colourFlipper = true;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {

                // Set all buttons with the same functions and put the starting pieces in their place
                Button tile = new Button();
                tile.setMaxSize(Double.MAX_VALUE,Double.MAX_VALUE);
                tile.setId("button_" + row + "_"+ col);

                // Flip the colour of the background to make a chess pattern
                if(row % 2 == 0) {
                    if (colourFlipper.equals(false)) {
                        tile.setBackground(Background.fill(Color.BLACK));
                        colourFlipper = true;
                    } else {
                        tile.setBackground(Background.fill(Color.WHITESMOKE));
                        colourFlipper = false;
                    }
                } else {
                    if (colourFlipper.equals(true)) {
                        tile.setBackground(Background.fill(Color.BLACK));
                        colourFlipper = false;
                    } else {
                        tile.setBackground(Background.fill(Color.WHITESMOKE));
                        colourFlipper = true;
                    }
                }

                // Set up each side with their respective images
                ImageView chessPiece = getImageViewStart(row, col);
                tile.setGraphic(chessPiece);

                // Give each tile an action when pressed
                final int column = col;
                final int row1 = row;
                tile.setOnAction(e -> handleTileSelection(column, row1));

                board.add(tile, col, row);

            }
        }
    }

    // Set up each side with their respective images
    private static ImageView getImageViewStart(int row, int col) {
        // set every tile as a clear image
        ImageView chessPiece = new ImageView("Game Assets/Clear tile.png");

        //player 2's board
        if(row == 0 && (col == 0 || col == 7)){
            chessPiece = new ImageView("Game Assets/Chess Castle.png");
        }
        if(row == 0 && (col == 1 || col == 6)){
            chessPiece = new ImageView("Game Assets/Chess Bishop.png");
        }
        if(row == 0 && (col == 2 || col == 5)){
            chessPiece = new ImageView("Game Assets/Chess Horse.png");
        }
        if(row == 0 && col == 3){
            chessPiece = new ImageView("Game Assets/Chess Queen.png");
        }
        if(row == 0 && col == 4){
            chessPiece = new ImageView("Game Assets/Chess king.png");
        }
        if(row == 1){
            chessPiece = new ImageView("Game Assets/Chess Pawn.png");
        }

        //player 1's board
        if(row == 7 && (col == 0 || col == 7)){
            chessPiece = new ImageView("Game Assets/Chess Castle.png");
        }
        if(row == 7 && (col == 1 || col == 6)){
            chessPiece = new ImageView("Game Assets/Chess Bishop.png");
        }
        if(row == 7 && (col == 2 || col == 5)){
            chessPiece = new ImageView("Game Assets/Chess Horse.png");
        }
        if(row == 7 && col == 3){
            chessPiece = new ImageView("Game Assets/Chess Queen.png");
        }
        if(row == 7 && col == 4){
            chessPiece = new ImageView("Game Assets/Chess king.png");
        }
        if(row == 6){
            chessPiece = new ImageView("Game Assets/Chess Pawn.png");
        }
        return chessPiece;
    }

    private void piecesCaptured() {


    }

    @FXML
    private void handleTileSelection(int col, int row) {
        if (!turnIndicator) return;


    }

    private javafx.scene.Node getTile(GridPane gridPane, int col, int row) {
        for (javafx.scene.Node node : gridPane.getChildren()) {
            if (GridPane.getColumnIndex(node) == col && GridPane.getRowIndex(node) == row) {
                return node;
            }
        }
        return null;
    }

    private void updateBoard() {
        System.out.println("hi");
        updateTurnIndicator();
    }

    @FXML
    void input_Into_Chat(KeyEvent event) {

    }

    @FXML
    void handleExit() {
        PageNavigator.navigateTo("startgame_chess");
    }

}
