
package main.java.server;

public class User {
    private String username;
    private ClientHandler handler;

    public User(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public ClientHandler getHandler() {
        return handler;
    }

    public void setHandler(ClientHandler handler) {
        this.handler = handler;
    }
}
