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
import javafx.scene.Node;
import javafx.scene.image.Image;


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

    // field to store the currently selected tile
    private Button selectedTile = null;

    String[] player1 = {"pawn", "castle", "bishop","knight","queen","king"};
    String[] player2 = {"pawn2", "castle2", "bishop2","knight2","queen2","king2"};


    @FXML
    public void initialize() {
        startingBoard();
        board.setGridLinesVisible(true);
        if (chat_Area != null) {
            chat_Area.setEditable(false);
        }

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

                // set the tile's piece type using UserData
                // player 2's board (top)
                if (row == 0 && (col == 0 || col == 7)) {
                    tile.setUserData("castle2");
                } else if (row == 0 && (col == 1 || col == 6)) {
                    tile.setUserData("bishop2");
                } else if (row == 0 && (col == 2 || col == 5)) {
                    tile.setUserData("knight2");
                } else if (row == 0 && col == 3) {
                    tile.setUserData("queen2");
                } else if (row == 0 && col == 4) {
                    tile.setUserData("king2");
                } else if (row == 1) {
                    tile.setUserData("pawn2");
                }
                // player 1's board (bottom)
                else if (row == 7 && (col == 0 || col == 7)) {
                    tile.setUserData("castle");
                } else if (row == 7 && (col == 1 || col == 6)) {
                    tile.setUserData("bishop");
                } else if (row == 7 && (col == 2 || col == 5)) {
                    tile.setUserData("knight");
                } else if (row == 7 && col == 3) {
                    tile.setUserData("queen");
                } else if (row == 7 && col == 4) {
                    tile.setUserData("king");
                } else if (row == 6) {
                    tile.setUserData("pawn");
                } else {
                    // all other tiles are empty
                    tile.setUserData("clear");
                }

                // Give each tile an action when pressed
                final int column = col;
                final int row1 = row;
                tile.setOnAction(e -> handleTileSelection(column, row1));

                board.add(tile,col,row);

            }
        }
    }

    // Set up each side with their respective images
    private static ImageView getImageViewStart(int row, int col) {
        // set every tile as a clear image
        ImageView chessPiece = new ImageView("Game Assets/Clear tile.png");

        //player 2's board
        if(row == 0 && (col == 0 || col == 7)){
            chessPiece = new ImageView("Game Assets/Chess Castle 2.png");
        }
        if(row == 0 && (col == 1 || col == 6)){
            chessPiece = new ImageView("Game Assets/Chess Bishop 2.png");
        }
        if(row == 0 && (col == 2 || col == 5)){
            chessPiece = new ImageView("Game Assets/Chess Horse 2.png");
        }
        if(row == 0 && col == 3){
            chessPiece = new ImageView("Game Assets/Chess Queen 2.png");
        }
        if(row == 0 && col == 4){
            chessPiece = new ImageView("Game Assets/Chess king 2.png");
        }
        if(row == 1){
            chessPiece = new ImageView("Game Assets/Chess Pawn 2.png");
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

    // Determines whether the button's graphic is the default clear tile image
    private boolean isClearTile(Button tile) {
        Object data = tile.getUserData();
        return data != null && data.equals("clear");
    }


    @FXML
    private void handleTileSelection(int col, int row) {
        // if no piece is selected and the clicked tile has a piece already mark it as selected,
        // if a piece is already selected move the selected piece's graphic to the clicked destination tile
        // set source tile back to a clear tile, remove any highlighting, update the turn indicator

        // turnIndicator commented out for testing purposes so you can move all the pieces around the screen to ensure they work
        // if (!turnIndicator) return;

        Button clickedTile = (Button)getTile(board, col, row);
        Object userName = clickedTile.getUserData();


        // case 1: no piece is selected yet
        if (selectedTile == null) {
            // only allow selection if this tile isn't an empty tile
            if (!isClearTile(clickedTile)) {
                selectedTile = clickedTile;
                // optionally (can remove) a visual indicator to show selection
                selectedTile.setStyle("-fx-border-color: red; -fx-border-width: 2;");
            }
        }
        // case 2: a piece is already selected
        else {
            // if the same tile is clicked, deselect it
            if (clickedTile == selectedTile) {
                selectedTile.setStyle(null);
                selectedTile = null;
                return;
            }

            // prevent moves onto a tile that already contains a piece
            if (!isClearTile(clickedTile)) {
                System.out.println("Cannot move onto a tile that already contains a piece.");
                selectedTile.setStyle(null);
                selectedTile = null;
                return;
            }

            // instead of transferring the same ImageView, create a new one bc of problems that occurred with moving the same ImageView
            ImageView selectedImageView = (ImageView) selectedTile.getGraphic();
            ImageView newImageView = new ImageView(selectedImageView.getImage());
            clickedTile.setGraphic(newImageView);
            clickedTile.setUserData(selectedTile.getUserData());

            // replace original tile's graphic with a clear tile
            selectedTile.setGraphic(new ImageView("Game Assets/Clear tile.png"));
            selectedTile.setUserData("clear");
            // remove the selection highlight
            selectedTile.setStyle(null);
            selectedTile = null;
            // update the board or turn indicator as needed
            updateTurnIndicator();
        }
    }


    private javafx.scene.Node getTile(GridPane gridPane, int col, int row) {
        for (Node node : gridPane.getChildren()) {
            Integer nodeCol = GridPane.getColumnIndex(node);
            Integer nodeRow = GridPane.getRowIndex(node);
            if (nodeCol != null && nodeRow != null) {
                if (nodeCol == col && nodeRow == row) {
                    return node;
                }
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
