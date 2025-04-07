package server;
import org.json.JSONObject;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a chat message with sender information and timestamp.
 */
public class Message {
    private final String content;
    private final User sender;
    private final LocalDateTime timestamp;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * Creates a new message
     *
     * @param content The message content
     * @param sender The sender of the message
     */
    public Message(String content, User sender) {
        this.content = content;
        this.sender = sender;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Formats the message for display to clients
     */
    public String format() {
        return String.format("[%s] %s: %s",
                timestamp.format(TIME_FORMATTER),
                sender.getUsername(),
                content);
    }

    /**
     * Returns the content of the message
     */
    public String getContent() {
        return content;
    }

    /**
     * Returns the sender of the message
     */
    public User getSender() {
        return sender;
    }

    /**
     * Returns the timestamp of the message
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        JSONObject json = new JSONObject();
        json.put("content", content);
        json.put("sender", sender != null ? sender.getUsername() : "null");
        json.put("timestamp", timestamp.format(TIME_FORMATTER));
        return json.toString();
    }
}