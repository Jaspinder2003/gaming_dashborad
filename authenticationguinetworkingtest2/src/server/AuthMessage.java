package server;



public class AuthMessage {
    private String type;
    private String action;
    private String username;
    private String password;

    public AuthMessage() {}

    public AuthMessage(String type, String action, String username, String password) {
        this.type = type;
        this.action = action;
        this.username = username;
        this.password = password;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
