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
            // Connect to the server (for logging/synchronization if needed)
            network.connect("localhost", 8080, this::handleServerMessage);
            System.out.println("Connected to server.");

            // Ask the user which game to play.
            System.out.print("Enter game type (connect4, tictactoe, go, chess): ");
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

            if (game.isGameOver()) {
                System.out.println("Game over! Winner: " + game.getWinner());
                break;
            }

            System.out.print("Enter your move (or 'quit' to exit): ");
            String input = scanner.nextLine().trim();
            if ("quit".equalsIgnoreCase(input)) {
                break;
            }

            try {
                // Delegate move parsing to the game instance.
                JSONObject move = game.parseMove(input);
                game.processMove(move);
                // Build the outgoing JSON request
                JSONObject request = new JSONObject();
                if (request.has("move")) request.remove("move");
                request.put("move", move);
                network.sendMessage(request);
            } catch (Exception e) {
                System.out.println("Invalid move: " + e.getMessage());
            }
        }
    }

    private void handleServerMessage(JSONObject message) {
        // Log any echoed message from the server.
        System.out.println("Server echoed: " + message.toString());
    }

    public static void main(String[] args) {
        new GameClient().start();
    }
}
