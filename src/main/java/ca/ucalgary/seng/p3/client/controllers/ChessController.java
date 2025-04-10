package ca.ucalgary.seng.p3.client.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.Node;

import java.util.Timer;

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
    private Label mPointAdv;

    @FXML
    private Label turnLabel;

    boolean turnIndicator = true;

    // field to store the currently selected tile
    private Button selectedTile = null;

    // Create a timer for the game
    private Timer time = new Timer();

    @FXML
    public void initialize() {
        startingBoard();
        board.setGridLinesVisible(true);
        if (chat_Area != null) {
            chat_Area.setEditable(false);
        }

//        opponent_Name.setText("PLAYER 2");
        timer.setText("10:00");
    }

    // Tracks who turn it is
    private void updateTurnIndicator() {
        if (!turnIndicator) {
            turnIndicator = true;
            // Change this to the usernames
            turnLabel.setText("PLAYER 1 TURN");
        } else {
            turnIndicator = false;
            turnLabel.setText("PLAYER 2 TURN");
        }
    }

    private void startingBoard() {

        // Initialize the board
        Boolean colourFlipper = true;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {

                // Set all buttons with the same functions and put the starting pieces in their place
                Button tile = new Button();
                tile.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                tile.setId("Button_" + row + "_" + col);

                // Flip the colour of the background to make a chess pattern
                if (row % 2 == 0) {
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
                    tile.setUserData("castle1");
                } else if (row == 7 && (col == 1 || col == 6)) {
                    tile.setUserData("bishop1");
                } else if (row == 7 && (col == 2 || col == 5)) {
                    tile.setUserData("knight1");
                } else if (row == 7 && col == 3) {
                    tile.setUserData("queen1");
                } else if (row == 7 && col == 4) {
                    tile.setUserData("king1");
                } else if (row == 6) {
                    tile.setUserData("pawn1");
                } else {
                    // all other tiles are empty
                    tile.setUserData("clear");
                }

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
        if (row == 0 && (col == 0 || col == 7)) {
            chessPiece = new ImageView("Game Assets/Chess Castle 2.png");
        }
        if (row == 0 && (col == 1 || col == 6)) {
            chessPiece = new ImageView("Game Assets/Chess Horse 2.png");
        }
        if (row == 0 && (col == 2 || col == 5)) {
            chessPiece = new ImageView("Game Assets/Chess Bishop 2.png");
        }
        if (row == 0 && col == 3) {
            chessPiece = new ImageView("Game Assets/Chess Queen 2.png");
        }
        if (row == 0 && col == 4) {
            chessPiece = new ImageView("Game Assets/Chess king 2.png");
        }
        if (row == 1) {
            chessPiece = new ImageView("Game Assets/Chess Pawn 2.png");
        }

        //player 1's board
        if (row == 7 && (col == 0 || col == 7)) {
            chessPiece = new ImageView("Game Assets/Chess Castle.png");
        }
        if (row == 7 && (col == 1 || col == 6)) {
            chessPiece = new ImageView("Game Assets/Chess Horse.png");
        }
        if (row == 7 && (col == 2 || col == 5)) {
            chessPiece = new ImageView("Game Assets/Chess Bishop.png");
        }
        if (row == 7 && col == 3) {
            chessPiece = new ImageView("Game Assets/Chess Queen.png");
        }
        if (row == 7 && col == 4) {
            chessPiece = new ImageView("Game Assets/Chess king.png");
        }
        if (row == 6) {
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

        // case 1: no piece is selected yet
        if (selectedTile == null) {
            // only allow selection if this tile isn't an empty tile
            if (!isClearTile(clickedTile)) {
                selectedTile = clickedTile;
                System.out.println(selectedTile.getId());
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

            String selectedPieceData = selectedTile.getUserData().toString();
            String clickPieceData = clickedTile.getUserData().toString();
            // prevent moves onto a tile that already contains a piece from your side
            if ((selectedPieceData.contains("1") && clickPieceData.contains("1")) && vaildMove(clickedTile) ||
                    (selectedPieceData.contains("2") && clickPieceData.contains("2") && vaildMove(clickedTile))) {
                Alert invalidMove = new Alert(Alert.AlertType.WARNING);
                invalidMove.setHeaderText("Invalid Move");
                invalidMove.setContentText("Your piece cannot move to the selected tile");
                invalidMove.show();
                selectedTile.setStyle(null);
                selectedTile = null;
                return;
            }

            // instead of transferring the same ImageView, create a new one bc of problems that occurred with moving the same ImageView
            ImageView selectedImageView = (ImageView) selectedTile.getGraphic();
            ImageView newImageView = new ImageView(selectedImageView.getImage());
            clickedTile.setGraphic(newImageView);
            clickedTile.setUserData(selectedTile.getUserData());

            checkMate(clickPieceData);
            setmPointAdv();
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

    private Boolean vaildMove(Button tile) {
        // Take the selected tile and calculate it proper movement
        // Implement it here
        if (!tile.getId().equals("A button with a valid move except without the not at the front")){
            return true;
        }
        return false;
    }

    private Boolean checkMate(String tile){
        if(tile.equals("king1")) {
            Alert gameEnd = new Alert(Alert.AlertType.CONFIRMATION);
            gameEnd.setHeaderText("PLAYER 2 WON");
            gameEnd.setContentText("Player 1 lost, Challenge them and try again");
            gameEnd.show();
            return true;
        }
        if(tile.equals("king2")) {
            Alert gameEnd = new Alert(Alert.AlertType.CONFIRMATION);
            gameEnd.setHeaderText("PLAYER 1 WON");
            gameEnd.setContentText("Player 2 lost, Challenge them and try again");
            gameEnd.show();
            return true;
        }

        return false;
    }

    // Based on How many pieces are captured will calculate the material point advantage
    private void setmPointAdv() {
        // Calculate the material point Advantage is and update the label after
        Integer player1Mpoint = 0;
        Integer player2Mpoint = 1;
        mPointAdv.setText(player1Mpoint.toString() + "/" + player2Mpoint.toString());
    }

    @FXML
    void input_Into_Chat(KeyEvent event) {

    }

    @FXML
    void handleExit() {
        PageNavigator.navigateTo("startgame_chess");
    }

}
