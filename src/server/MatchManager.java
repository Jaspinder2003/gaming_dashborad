package server;

import java.net.Socket;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class MatchManager {
    // Mapping from a username to its corresponding socket.
    private static Map<String, Socket> userSocketMap = new ConcurrentHashMap<>();
    // Mapping from a username to its opponent's username.
    private static Map<String, String> matchedPairs = new ConcurrentHashMap<>();

    /** Registers a connection for the user. */
    public static void addUser(String username, Socket socket) {
        userSocketMap.put(username, socket);
        System.out.println("Registered user: " + username + " at " + socket.getRemoteSocketAddress());
    }

    /** Returns the socket associated with the given username. */
    public static Socket getSocket(String username) {
        return userSocketMap.get(username);
    }

    /**
     * Once two players are matched, record the pair.
     */
    public static void addMatch(String username1, String username2) {
        matchedPairs.put(username1, username2);
        matchedPairs.put(username2, username1);
        System.out.println("Match established: " + username1 + " ↔ " + username2);
    }

    /** Returns the opponent's username for the given username. */
    public static String getOpponentUsername(String username) {
        return matchedPairs.get(username);
    }

    /** Returns the socket for the opponent of the given username. */
    public static Socket getOpponentSocket(String username) {
        String opponent = getOpponentUsername(username);
        if (opponent != null) {
            return getSocket(opponent);
        }
        return null;
    }

    /** Removes the mapping for a user (and its match if applicable) when disconnecting. */
    public static void removeUser(String username) {
        userSocketMap.remove(username);
        String opponent = matchedPairs.remove(username);
        if (opponent != null) {
            matchedPairs.remove(opponent);
        }
    }
}
