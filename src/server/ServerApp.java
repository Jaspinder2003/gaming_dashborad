package server;

import java.io.IOException;

public class ServerApp {
    public static void main(String[] args) {
        ServerNetworkManager server = new ServerNetworkManager();

        try {
            server.start(8080, json -> System.out.println("Server received:\n" + json.toString(2)));

            System.out.println("Press Enter to stop server...");
            System.in.read();

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        } finally {
            server.stop();
        }
    }
}