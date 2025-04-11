package ca.ucalgary.seng.p3.client.game_client;

import ca.ucalgary.seng.p3.client.ClientNetworkManager;
import ca.ucalgary.seng.p3.client.controllers.GameController;
import ca.ucalgary.seng.p3.client.gamelogic.*;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.util.Scanner;

public class GameClient {
    private final ClientNetworkManager network;
    private final Scanner scanner;
    private boolean playerOneLocal;
    private GeneralPlayer remotePlayer;
    private GameInterface game;
    private String username;
    private String gameType;
    // Flag to indicate whether a match has been made.
    private volatile boolean matchFound = false;

    public GameClient() {
        this.network = new ClientNetworkManager();
        this.scanner = new Scanner(System.in);
    }

    public void start(String username, String gameType) {
        try {
            // Connect to the server.
            network.connect("localhost", 8080, this::handleServerMessage);
            System.out.println("Connected to server.");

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
            try {
                boolean gameOver = remotePlayer.updateGame(null);

                JSONObject request = new JSONObject();
                request.put("type", "GAME_UPDATE");
                request.put("username", username);
                //request.put("move", move);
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
            finalStats.put("playerOneTurns", game.getPlayerOneTurns());
            finalStats.put("playerTwoTurns", game.getPlayerTwoTurns());
            finalStats.put("gameType", gameType);
            //finalStats.put("moves", game.getGameState().opt("moves"));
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

            try {
                playerOneLocal = message.getBoolean("playerOneLocal");
            } catch (JSONException e) {
                // handle invalid value type
            }
            // remotePlayer = GameGuiFactory.createGUI(gameType, playerOneLocal, network).getRemotePlayer();
            // game = remotePlayer.getGame();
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
}
