package client;

import client.games.GameFactory;
import client.games.GameInterface;
import org.json.JSONObject;
import java.io.IOException;
import java.util.Scanner;

public class GameClient {
    private final ClientNetworkManager network;
    private final Scanner scanner;
    private GameInterface game;

    public GameClient() {
        this.network = new ClientNetworkManager();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        try {
            // Connect to the server for logging/synchronization.
            network.connect("localhost", 8080, this::handleServerMessage);
            System.out.println("Connected to server.");

            // Ask the user which game to play.
            System.out.print("Enter game type (chess, connect4, tictactoe, go): ");
            String gameType = scanner.nextLine().trim();
            game = GameFactory.createGame(gameType);
            System.out.println("Game " + gameType + " started!");

            // Start the game loop.
            gameLoop();
        } catch (IOException e) {
            System.err.println("Connection error: " + e.getMessage());
        } finally {
            network.disconnect();
        }
    }

    private void gameLoop() {
        while (true) {
            System.out.println("\nCurrent Game State:");
            System.out.println(game.getGameState().toString(2));

            System.out.print("Enter your move (or 'quit' to exit): ");
            String input = scanner.nextLine().trim();
            if ("quit".equalsIgnoreCase(input)) {
                break;
            }

            try {
                // Parse the user input into a move object.
                JSONObject move = game.parseMove(input);
                // Update local game state with the new move.
                boolean gameOver = game.updateGame(move);
                // Build a JSON object with the move and send to the server.
                JSONObject request = new JSONObject();
                request.put("move", move);
                network.sendMessage(request);

                // If the move ends the game, create final stats and send.
                if (gameOver) {
                    JSONObject finalStats = new JSONObject();
                    finalStats.put("finalStats", true);
                    finalStats.put("winner", game.getWinner());
                    finalStats.put("playerOneTurns", game.getPlayerOneTurns());
                    finalStats.put("playerTwoTurns", game.getPlayerTwoTurns());
                    finalStats.put("gameType", game.getGameState().optString("gameType"));
                    finalStats.put("moves", game.getGameState().opt("moves"));
                    network.sendMessage(finalStats);
                    System.out.println("Final stats sent to server: " + finalStats.toString());
                }
            } catch (Exception e) {
                System.out.println("Invalid move: " + e.getMessage());
            }
        }
    }

    private void handleServerMessage(JSONObject update) {
        // Process an incoming update (e.g., opponent's move).
        boolean gameOver = game.updateGame(update);
        if (gameOver) {
            JSONObject finalStats = new JSONObject();
            finalStats.put("finalStats", true);
            finalStats.put("winner", game.getWinner());
            finalStats.put("playerOneTurns", game.getPlayerOneTurns());
            finalStats.put("playerTwoTurns", game.getPlayerTwoTurns());
            finalStats.put("gameType", game.getGameState().optString("gameType"));
            finalStats.put("moves", game.getGameState().opt("moves"));
            try {
                network.sendMessage(finalStats);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            System.out.println("Final stats sent to server: " + finalStats.toString());
        }
        System.out.println("Received update: " + update.toString());
    }

    public static void main(String[] args) {
        new GameClient().start();
    }
}
