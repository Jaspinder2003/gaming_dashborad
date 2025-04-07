package server;

import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MatchManager {
    // Map a client socket to its opponent.
    private static Map<Socket, Socket> matchMap = new ConcurrentHashMap<>();

    public static void addMatch(Socket client1, Socket client2) {
        matchMap.put(client1, client2);
        matchMap.put(client2, client1);
        System.out.println("Match made between " + client1.getRemoteSocketAddress() +
                " and " + client2.getRemoteSocketAddress());
    }

    public static Socket getOpponent(Socket client) {
        return matchMap.get(client);
    }

    public static void removeMatch(Socket client) {
        Socket opponent = matchMap.remove(client);
        if (opponent != null) {
            matchMap.remove(opponent);
        }
    }
}
