package server;

public class User {
    private String username;
    private ClientHandler handler;

    public User(String username, ClientHandler handler) {
        this.username = username;
        this.handler = handler;
    }

    public String getUsername() {
        return username;
    }

    public ClientHandler getHandler() {
        return handler;
    }

    // Add this method to delegate sending to the handler
    public void sendMessage(String message) {
        handler.sendMessage(message);
    }
}
