
package server;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ChatRoom {
    private final Set<User> users = ConcurrentHashMap.newKeySet();

    public void join(User user) {
        users.add(user);
        broadcast(new Message(user.getUsername() + " has joined the chat.", user));
    }

    public void leave(User user) {
        users.remove(user);
        broadcast(new Message(user.getUsername() + " has left the chat.", user));
    }

    public void broadcast(Message message) {
      for (User user : users) {
           System.out.println("[SENT to " + user.getUsername() + "] " + message);
           user.sendMessage(message.format());
         } }

}
