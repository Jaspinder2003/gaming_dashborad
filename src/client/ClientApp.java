package client;

import org.json.JSONObject;

import java.io.IOException;

public class ClientApp {
    public static void main(String[] args) {
        ClientNetworkManager client = new ClientNetworkManager();

        try {
            client.connect("localhost", 8080, json -> {
                System.out.println("Client received:\n" + json.toString(2));
            });

            // Send sample message
            JSONObject message = new JSONObject();
            message.put("command", "hello");
            message.put("value", 42);
            client.sendMessage(message);

            System.out.println("Press Enter to disconnect...");
            System.in.read();

        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
        } finally {
            client.disconnect();
        }
    }
}