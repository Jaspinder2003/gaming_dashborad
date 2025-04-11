package client.gui;

import client.games.GeneralPlayer;
import client.games.chess.ChessPlayer;
import client.games.connect4.Connect4Player;
import client.games.go.GoPlayer;
import client.games.tictactoe.TicTacToePlayer;

public class GuiFactory {
    public static GameController<?> createGUI(String gameType, GeneralPlayer player) {
        return switch (gameType.toLowerCase()) {
            case "chess" -> new ChessController((ChessPlayer) player);
            case "connect4" -> new Connect4Controller((Connect4Player) player);
            case "tictactoe" -> new TicTacToeController((TicTacToePlayer) player);
            case "go" -> new GoController((GoPlayer) player);
            default -> throw new IllegalArgumentException("Unknown game type: " + gameType);
        };
    }
}
