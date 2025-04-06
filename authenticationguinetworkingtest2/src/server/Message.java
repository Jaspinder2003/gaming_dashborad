package server;



public class Message {
    private String type;
    private String sender;
    private String content;
    private String status;

    public String getStatus() {
    return status;
}
public void setStatus(String status) {
this.status = status;
}

    public Message() {}

    public Message(String type, String sender, String content) {
        this.type = type;
        this.sender = sender;
        this.content = content;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
