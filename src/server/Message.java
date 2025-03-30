package server;

public class Message {
    private String text;
    private long timestamp;
    
    // Constructors, getters, setters
    public Message() {}
    
    public Message(String text, long timestamp) {
        this.text = text;
        this.timestamp = timestamp;
    }
    
    // Add getters and setters
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}