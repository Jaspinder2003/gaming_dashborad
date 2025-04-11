package client.gui;

import client.games.GameInterface;
import client.games.GeneralPlayer;

public class GuiFactory {
    public static GameController<?> createGUI(String gameType, GeneralPlayer player) {
        return switch (gameType.toLowerCase()) {
            case "chess" -> new ChessController(player);
            case "connect4" -> new Connect4Controller(player);
            case "tictactoe" -> new TicTacToeController(player);
            case "go" -> new GoController(player);
            default -> throw new IllegalArgumentException("Unknown game type: " + gameType);
        };
    }
}
