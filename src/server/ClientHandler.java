package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            // Set up input and output streams for client communication
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // Ask the client for a username
            out.println("Enter your username: ");
            this.username = in.readLine();

            // Check if the username is unique
            synchronized (TCPserverLoadTester.clients) {
                for (String client : TCPserverLoadTester.usernames) {
                    if (client.equals(this.username)) {
                        out.println("Username already taken. Please choose a different one.");
                        socket.close();  // Reject the connection if username is taken
                        return;
                    }
                }
                // If username is unique, add this client to the list
                TCPserverLoadTester.clients.add(this);
                TCPserverLoadTester.usernames.add(username);
            }

            // Notify the client that they have successfully joined
            out.println("Welcome to our chatbot " + username + "! You can start chatting.");
            TCPserverLoadTester.broadcast(username + " has joined the chat!");

            // Message loop
            String message;
            while (true) {
                try {
                    message = in.readLine();
                    if (message == null) {
                        System.out.println("Client " + username + " disconnected.");
                        break;
                    }

                    String fullMessage = username + ": " + message;
                    System.out.println("[" + java.time.LocalTime.now() + "] " + fullMessage);

                    TCPserverLoadTester.broadcast(fullMessage);
                } catch (IOException e) {
                    System.out.println("Error reading from " + username + ": " + e.getMessage());
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Connection error with client: " + e.getMessage());
        } finally {
            closeConnections();
        }
    }

    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
            out.flush(); //ensure message is pushed out immediately reducing delays and lag for optimization
        }
    }

    public String getUsername() {
        return this.username;
    }

    private void closeConnections() {
        try {
            System.out.println("Cleaning up client: " + username);
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
            TCPserverLoadTester.removeClient(this);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
