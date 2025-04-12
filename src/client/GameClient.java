package client;

import client.games.GameFactory;
import client.games.GameInterface;
import client.games.GeneralPlayer;
import client.gui.GuiFactory;
import org.json.JSONObject;
import java.io.IOException;
import java.util.Scanner;

public class GameClient {
    private final ClientNetworkManager network;
    private final Scanner scanner;
    private GameInterface game;
    private int localPlayerNum;
    private GeneralPlayer remotePlayer;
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
            // Connect to the server.
            network.connect("localhost", 8080, this::handleServerMessage);
            System.out.println("Connected to server.");

            // Prompt the user for a username and game type.
            System.out.print("Enter your username: ");
            username = scanner.nextLine().trim();

            System.out.print("Enter game type (chess, connect4, tictactoe, go): ");
            gameType = scanner.nextLine().trim();

            // Send a MATCH_REQUEST message.
            JSONObject matchRequest = new JSONObject();
            matchRequest.put("type", "MATCH_REQUEST");
            matchRequest.put("username", username);
            matchRequest.put("gameType", gameType);
            network.sendMessage(matchRequest);
            System.out.println("Match request sent. Waiting for a match...");

            // Wait until a match is found.
            while (!matchFound) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    // Handle interruption if needed.
                }
            }
            System.out.println("Match found! Starting game.");

            // Create a game instance and start the game loop.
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
                JSONObject move = game.parseMove(input);
                boolean gameOver = game.updateGame(move);

                JSONObject request = new JSONObject();
                request.put("type", "GAME_UPDATE");
                request.put("username", username);
                request.put("move", move);
                network.sendMessage(request);
                System.out.println("Sent game update: " + request.toString());

                if (gameOver) {
                    sendFinalStats();
                    break;
                }
            } catch (Exception e) {
                System.out.println("Invalid move: " + e.getMessage());
            }
        }
    }

    private void sendFinalStats() {
        try {
            JSONObject finalStats = new JSONObject();
            finalStats.put("type", "GAME_UPDATE");  // Optionally, use a different type.
            finalStats.put("username", username);
            finalStats.put("winner", game.getWinner());

            //Add turns of the local Player.
            if (localPlayerNum == 1) {
                finalStats.put("playerOneTurns", game.getPlayerOneTurns());
            } else  if (localPlayerNum == 2) {
                finalStats.put("playerTwoTurns", game.getPlayerTwoTurns());
            }
            finalStats.put("gameType", gameType);
            finalStats.put("moves", game.getGameState().opt("moves"));
            network.sendMessage(finalStats);
            System.out.println("Game over. Final stats sent: " + finalStats.toString());
        } catch (IOException ex) {
            System.err.println("Error sending final stats: " + ex.getMessage());
        }
    }

    /**
     * Handles incoming messages from the server.
     */
    private void handleServerMessage(JSONObject message) {
        String type = message.optString("type", "");
        if (type.equals("MATCH_FOUND")) {
            // Retrieve opponent info and alert the user.
            String opponent = message.optString("opponent", "Unknown");
            System.out.println("Match found! Your opponent is: " + opponent);
            matchFound = true;

            game = GameFactory.createGame(gameType);
            localPlayerNum = message.optInt("playerNum");

            if (localPlayerNum == 1) {
                remotePlayer = game.getPlayerTwo();
                game.getPlayerOne().setNetwork(network);
            }
            else if (localPlayerNum == 2) {
                remotePlayer = game.getPlayerOne();
                game.getPlayerTwo().setNetwork(network);
            } // else handle invalid playerNum

            remotePlayer.setGUI(GuiFactory.createGUI(gameType, remotePlayer));
            System.out.println("Game started");
        } else if (type.equals("GAME_UPDATE")) {
            boolean gameOver = remotePlayer.updateGame(message);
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
