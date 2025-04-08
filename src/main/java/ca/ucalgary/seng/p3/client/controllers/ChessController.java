package ca.ucalgary.seng.p3.client.controllers;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;

import java.util.HashMap;
import java.util.Map;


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

    Map<String, Button> pos = new HashMap<>();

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
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {

                // set all buttons with the same functions and put the starting pieces in their place
                Button tile = new Button();
                tile.setId("button_" + row + "_"+ col);
                pos.put(tile.getId(), tile);

                if ((col == 0 && row == 0) || (col == 7 && row == 7)) {
                    tile.setGraphic(new ImageView("Game Assets/Chess Castle.png"));
                }

                if ((col == 1 && row == 0) || (col == 6 && row == 7)) {
                    tile.setGraphic(new ImageView("Game Assets/Chess Bishop.png"));
                }

                if ((col == 2 && row == 0) || (col == 5 && row == 7)) {
                    tile.setGraphic(new ImageView("Game Assets/Chess Horse.png"));
                }

                if (col == 3 && row == 0) {
                    tile.setGraphic(new ImageView("Game Assets/Chess Queen.png"));
                }

                if (col == 4 && row == 0) {
                    tile.setGraphic(new ImageView("Game Assets/Chess king.png"));
                    break;
                }
                if (row == 2) {
                    tile.setGraphic(new ImageView("Game Assets/Chess Pawn.png"));
                    break;
                }

                tile.setOnAction(new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(ActionEvent e) {
                        Button tile = (Button) e.getSource();
                        String graphicChange = tile.getGraphic().getId();
                        switch (graphicChange) {
                            case ("Game Assets/ Chess Castle.png"):
                                tile.setGraphic(new ImageView("Game Assets/Chess Castle Selected.png"));
                                break;

                            case ("Game Assets/Chess Bishop.png"):
                                tile.setGraphic(new ImageView("Game Assets/Chess Bishop Selected.png"));
                                break;

                            case ("Game Assets/Chess Horse.png"):
                                tile.setGraphic(new ImageView("Game Assets/Chess Horse Selected.png"));
                                break;

                            case ("Game Assets/Chess Queen.png"):
                                tile.setGraphic(new ImageView("Game Assets/Chess Queen Selected.png"));
                                break;

                            case ("Game Assets/Chess king.png"):
                                tile.setGraphic(new ImageView("Game Assets/Chess king Selected.png"));
                                break;

                            default:
                                tile.setGraphic(new ImageView("Game Assets/Chess Pawn Selected.png"));
                                break;

                        }

                    }
                });

                if (row % 2 == 0) {
                    tile.setBackground(Background.fill(Color.BLACK));
                } else {
                    tile.setBackground(Background.fill(Color.WHITESMOKE));
                }
                tile.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                board.add(tile, col, row);

            }
        }
    }

    private void piecesCaptured() {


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
