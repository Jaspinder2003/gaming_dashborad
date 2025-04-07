package server;
import org.json.JSONObject;
import java.time.LocalDateTime;

public class Message {
    private final String content;
    private final User sender;
    private final LocalDateTime timestamp;

    public String format() {
    return "[" + timestamp.toLocalTime() + "] " + sender.getUsername() + ": " + content;
}





@Override
public String toString() {
    JSONObject json = new JSONObject();
    json.put("content", content);
    json.put("sender", sender != null ? sender.getUsername() : "null");
    json.put("timestamp", timestamp.toString());
    return json.toString();
}


    public Message(String content, User sender) {
        this.content = content;
        this.sender = sender;
        this.timestamp = LocalDateTime.now();
    }


}
