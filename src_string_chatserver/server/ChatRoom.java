
package main.java.server;

import java.util.HashSet;
import java.util.Set;

public class ChatRoom {
    private final Set<User> users = new HashSet<>();

    public synchronized void join(User user) {
        users.add(user);
        broadcast(new Message("status", user.getUsername(), user.getUsername() + " has joined the chat."));
    }

    public synchronized void leave(User user) {
        users.remove(user);
        broadcast(new Message("status", user.getUsername(), user.getUsername() + " has left the chat."));
    }

    public synchronized void broadcast(Message message) {
        for (User u : users) {
            u.getHandler().sendMessage(message);
        }
    }
}
