package commonfiles.commands.chess;

import commonfiles.commands.StartGame;

public class StartChessGame extends StartGame {
    public boolean whitePlayer;

    // Client will create chess game GUI from appropriate perspective based on truth value of "whitePlayer"
    // and use the static fields of the InitialBoardLayout class to initialize the presented board layout in the GUI
}
