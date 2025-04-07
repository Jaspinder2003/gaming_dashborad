package client;

import org.json.JSONObject;
import java.io.IOException;
import java.util.Scanner;
import java.util.UUID;

public class GameClient {
    private final ClientNetworkManager network;
    private final String playerId;
    private String currentGameId;
    private int playerNumber;
    private Scanner scanner;

    public GameClient() {
        this.network = new ClientNetworkManager();
        this.playerId = UUID.randomUUID().toString();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        try {
            System.out.print("Enter server address: ");
            String host = scanner.nextLine();

            network.connect(host, 8080, this::handleServerMessage);
            System.out.println("Connected to server. Your ID: " + playerId);

            mainMenu();

        } catch (IOException e) {
            System.err.println("Connection error: " + e.getMessage());
        } finally {
            network.disconnect();
        }
    }

    private void mainMenu() throws IOException {
        while (true) {
            System.out.println("\nMain Menu");
            System.out.println("1. Create Game Lobby");
            System.out.println("2. Join Game Lobby");
            System.out.println("3. Exit");
            System.out.print("Choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    createLobby();
                    break;
                case "2":
                    joinLobby();
                    break;
                case "3":
                    return;
                default:
                    System.out.println("Invalid choice");
            }
        }
    }

    private void createLobby() throws IOException {
        System.out.print("Enter game type (connect4/ticTacToe/checkers): ");
        String gameType = scanner.nextLine();

        JSONObject request = new JSONObject();
        request.put("type", "CREATE_LOBBY");
        request.put("playerId", playerId);
        request.put("gameType", gameType);

        network.sendMessage(request);
        System.out.println("Lobby created. Waiting for opponent...");
    }

    private void joinLobby() {
        System.out.print("Enter lobby ID: ");
        String lobbyId = scanner.nextLine();

        JSONObject request = new JSONObject();
        request.put("type", "JOIN_LOBBY");
        request.put("playerId", playerId);
        request.put("lobbyId", lobbyId);

        try {
            network.sendMessage(request);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void handleServerMessage(JSONObject message) {
        String type = message.optString("type", "");
        String status = message.optString("status", "");

        if (status.equals("error")) {
            System.out.println("Error: " + message.getString("message"));
            return;
        }

        switch (type) {
            case "lobby_created":
                System.out.println("Lobby ID: " + message.getString("lobbyId"));
                break;

            case "game_started":
                currentGameId = message.getString("gameId");
                playerNumber = message.getInt("playerNumber");
                System.out.println("Game started! You are Player " + playerNumber);
                displayGameState(message.getJSONObject("gameState"));
                gameLoop();
                break;

            case "move_result":
                displayGameState(message.getJSONObject("gameState"));
                if (message.getBoolean("gameOver")) {
                    System.out.println("Game over! Winner: " + message.optString("winner", "Draw"));
                    currentGameId = null;
                } else {
                    System.out.println("Opponent's turn");
                }
                break;

            default:
                System.out.println("Server: " + message);
        }
    }

    private void gameLoop() {
        while (currentGameId != null) {
            System.out.print("Enter your move (or 'quit' to exit): ");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("quit")) {
                currentGameId = null;
                return;
            }

            try {
                JSONObject move = parseMove(input);
                JSONObject request = new JSONObject();
                request.put("type", "MAKE_MOVE");
                request.put("playerId", playerId);
                request.put("gameId", currentGameId);
                request.put("move", move);

                network.sendMessage(request);
            } catch (Exception e) {
                System.out.println("Invalid move: " + e.getMessage());
            }
        }
    }

    private JSONObject parseMove(String input) {
        // This would be game-specific
        JSONObject move = new JSONObject();
        move.put("type", "basic");
        move.put("position", input);
        return move;
    }

    private void displayGameState(JSONObject gameState) {
        // This would be game-specific
        System.out.println("\nCurrent Game State:");
        System.out.println(gameState.toString(2));
    }

    public static void main(String[] args) {
        new GameClient().start();
    }
}