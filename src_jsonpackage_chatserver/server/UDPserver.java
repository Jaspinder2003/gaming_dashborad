
package server;

import java.io.IOException;
import java.net.*;
import java.util.*;

public class UDPserver {
    private static final int PORT = 9090;
    private static final int BUFFER_SIZE = 1024;
    private static final ChatRoom chatRoom = new ChatRoom();
    private static final Map<InetSocketAddress, UDPUser> userMap = new HashMap<>();

    public static void main(String[] args) {
        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            byte[] buffer = new byte[BUFFER_SIZE];

            System.out.println("UDP Server started on port " + PORT);

            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String received = new String(packet.getData(), 0, packet.getLength());
                InetSocketAddress senderAddr = new InetSocketAddress(packet.getAddress(), packet.getPort());

                UDPUser user = userMap.get(senderAddr);
                if (user == null) {
                    user = new UDPUser(received.trim(), senderAddr);
                    userMap.put(senderAddr, user);
                    chatRoom.join(user);
                    continue;
                }

                Message message = new Message(received, user);
                chatRoom.broadcast(message);

                // Send response to all users
                for (UDPUser u : userMap.values()) {
                  byte[] response = message.format().getBytes();
                    DatagramPacket responsePacket = new DatagramPacket(response, response.length,
                            u.getAddress().getAddress(), u.getAddress().getPort());
                    socket.send(responsePacket);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
