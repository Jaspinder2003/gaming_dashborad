package server;

import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import server.games.*;

public class GameManager {
    private final Map<String, GameInterface> activeGames = new HashMap<>();
    private final Map<String, GameLobby> waitingLobbies = new HashMap<>();

    public JSONObject createLobby(String playerId, String gameType) {
        String lobbyId = UUID.randomUUID().toString();
        GameLobby lobby = new GameLobby(playerId, gameType);
        waitingLobbies.put(lobbyId, lobby);

        JSONObject response = new JSONObject();
        response.put("status", "waiting");
        response.put("lobbyId", lobbyId);
        response.put("gameType", gameType);
        return response;
    }

    public JSONObject joinLobby(String playerId, String lobbyId) {
        GameLobby lobby = waitingLobbies.get(lobbyId);
        if (lobby == null) {
            return createErrorResponse("Lobby not found");
        }

        String gameId = UUID.randomUUID().toString();
        GameInterface game = createGameInstance(lobby.getGameType(),
                lobby.getHostId(),
                playerId);
        activeGames.put(gameId, game);
        waitingLobbies.remove(lobbyId);

        JSONObject response = new JSONObject();
        response.put("status", "started");
        response.put("gameId", gameId);
        response.put("gameState", game.getGameState());
        response.put("playerNumber", game.getPlayerNumber(playerId));
        return response;
    }

    public JSONObject processGameMove(String gameId, String playerId, JSONObject moveData) {
        GameInterface game = activeGames.get(gameId);
        if (game == null) {
            return createErrorResponse("Game not found");
        }

        JSONObject result = game.processMove(playerId, moveData);
        result.put("gameState", game.getGameState());
        result.put("gameOver", game.isGameOver());

        if (game.isGameOver()) {
            result.put("winner", game.getWinner());
            activeGames.remove(gameId);
        }

        return result;
    }

    private GameInterface createGameInstance(String gameType, String player1, String player2) {
        switch (gameType.toLowerCase()) {
            case "connect4":
                return new Connect4Game(player1, player2);
            //case "tictactoe":
               // return new TicTacToe(player1, player2);
            //case "go":
              //  return new GoGame(player1, player2);
            //case "chess":
              //  return new ChessGame(player1, player2);
            default:
                throw new IllegalArgumentException("Unknown game type");
        }
    }

    private JSONObject createErrorResponse(String message) {
        JSONObject response = new JSONObject();
        response.put("status", "error");
        response.put("message", message);
        return response;
    }

    private static class GameLobby {
        private final String hostId;
        private final String gameType;

        public GameLobby(String hostId, String gameType) {
            this.hostId = hostId;
            this.gameType = gameType;
        }

        public String getHostId() { return hostId; }
        public String getGameType() { return gameType; }
    }
}