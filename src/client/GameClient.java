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
    private String username;
    private String gameType;
    // Flag to indicate whether a match has been made.
    private volatile boolean matchFound = false;

    public GameClient() {
        this.network = new ClientNetworkManager();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        try {
            // Connect to the server (for logging and message relay)
            network.connect("localhost", 8080, this::handleServerMessage);
            System.out.println("Connected to server.");

            // Prompt the user for a username and game type.
            System.out.print("Enter your username: ");
            username = scanner.nextLine().trim();

            System.out.print("Enter game type (chess, connect4, tictactoe, go): ");
            gameType = scanner.nextLine().trim();

            // Send a MATCH_REQUEST message to join matchmaking.
            JSONObject matchRequest = new JSONObject();
            matchRequest.put("type", "MATCH_REQUEST");
            matchRequest.put("username", username);
            matchRequest.put("gameType", gameType);
            network.sendMessage(matchRequest);
            System.out.println("Match request sent. Waiting for a match...");

            // Wait until a match is found. (The server must send a MATCH_FOUND message.)
            while (!matchFound) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    // You can log or handle interruption if needed.
                }
            }
            System.out.println("Match found! Starting game.");

            // Now create a local game instance and start the game loop.
            game = GameFactory.createGame(gameType);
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
                // Parse user input into a move JSONObject using game-specific logic.
                JSONObject move = game.parseMove(input);
                // Update the local game state with the new move.
                boolean gameOver = game.updateGame(move);

                // Build and send a GAME_UPDATE message containing the move and sender’s username.
                JSONObject request = new JSONObject();
                request.put("type", "GAME_UPDATE");
                request.put("username", username);
                request.put("move", move);
                network.sendMessage(request);
                System.out.println("Sent game update: " + request.toString());

                // If the update indicates that the game is over, send final stats and exit.
                if (gameOver) {
                    sendFinalStats();
                    break;
                }
            } catch (Exception e) {
                System.out.println("Invalid move: " + e.getMessage());
            }
        }
    }

    /**
     * Constructs a final statistics JSONObject containing the final game stats
     * and sends it to the server.
     */
    private void sendFinalStats() {
        try {
            JSONObject finalStats = new JSONObject();
            finalStats.put("type", "GAME_UPDATE");  // You could also use a separate type if desired.
            finalStats.put("username", username);
            finalStats.put("finalStats", true);
            finalStats.put("winner", game.getWinner());
            finalStats.put("playerOneTurns", game.getPlayerOneTurns());
            finalStats.put("playerTwoTurns", game.getPlayerTwoTurns());
            finalStats.put("gameType", game.getGameState().optString("gameType"));
            finalStats.put("moves", game.getGameState().opt("moves"));
            network.sendMessage(finalStats);
            System.out.println("Game over. Final stats sent to server: " + finalStats.toString());
        } catch (IOException ex) {
            System.err.println("Error sending final stats: " + ex.getMessage());
        }
    }

    /**
     * Handles incoming messages from the server.
     * When a MATCH_FOUND message is received, it sets a flag so the game can start.
     * Also handles GAME_UPDATE messages from the opponent.
     */
    private void handleServerMessage(JSONObject message) {
        String type = message.optString("type", "");
        if (type.equals("MATCH_FOUND")) {
            // Server signals that a match has been made.
            System.out.println("Server message: MATCH_FOUND received.");
            matchFound = true;
        } else if (type.equals("GAME_UPDATE")) {
            // Process a GAME_UPDATE message from the opponent.
            boolean gameOver = game.updateGame(message);
            if (gameOver) {
                sendFinalStats();
            }
            System.out.println("Received game update: " + message.toString());
        } else {
            System.out.println("Received unknown message: " + message.toString());
        }
    }

    public static void main(String[] args) {
        new GameClient().start();
    }
}
