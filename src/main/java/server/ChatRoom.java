package server;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages a chat room with multiple users and broadcasts messages.
 */
public class ChatRoom {
    private final Set<User> users = ConcurrentHashMap.newKeySet();

    /**
     * Adds a user to the chat room and broadcasts a join message
     *
     * @param user The user to add
     */
    public void join(User user) {
        users.add(user);
        broadcastSystemMessage(user.getUsername() + " has joined the chat.");
    }

    /**
     * Removes a user from the chat room and broadcasts a leave message
     *
     * @param user The user to remove
     */
    public void leave(User user) {
        users.remove(user);
        broadcastSystemMessage(user.getUsername() + " has left the chat.");
    }

    /**
     * Broadcasts a message to all users in the chat room
     *
     * @param message The message to broadcast
     */
    public void broadcast(Message message) {
        for (User user : users) {
            try {
                String formattedMessage = message.format();
                System.out.println("[SENT to " + user.getUsername() + "] " + formattedMessage);
                user.sendMessage(formattedMessage);
            } catch (Exception e) {
                System.err.println("Error sending message to " + user.getUsername() + ": " + e.getMessage());
            }
        }
    }

    /**
     * Broadcasts a system message to all users
     *
     * @param content The content of the system message
     */
    private void broadcastSystemMessage(String content) {
        for (User user : users) {
            try {
                String formattedMessage = "[SYSTEM] " + content;
                System.out.println("[SENT to " + user.getUsername() + "] " + formattedMessage);
                user.sendMessage(formattedMessage);
            } catch (Exception e) {
                System.err.println("Error sending system message to " + user.getUsername() + ": " + e.getMessage());
            }
        }
    }

    /**
     * Returns the number of users in the chat room
     */
    public int getUserCount() {
        return users.size();
    }
}