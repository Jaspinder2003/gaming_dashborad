
package server;

import java.time.LocalDateTime;

public class Message {
    private final String content;
    private final User sender;
    private final LocalDateTime timestamp;

    public Message(String content, User sender) {
        this.content = content;
        this.sender = sender;
        this.timestamp = LocalDateTime.now();
    }

    public String format() {
        return "[" + timestamp.toLocalTime() + "] " + sender.getUsername() + ": " + content;
    }
}
