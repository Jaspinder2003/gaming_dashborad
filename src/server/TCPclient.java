package server;
//We can use Java's Non Blocking IO NIO to have better load handling capacity if userbase grows significantly for program
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class TCPclient {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int PORT = 12345;

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_ADDRESS, PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            // Ask the user for a username
            //System.out.print("Enter your username: ");
            //String username = scanner.nextLine();

            // Send the username to the server
           // out.println(username);

            // Listen for incoming messages from the server in a separate thread
            Thread listener = new Thread(() -> {
                try {
                    String message;
                    while ((message = in.readLine()) != null) {
                        System.out.println("[" + java.time.LocalTime.now() + "] " + message);
                        // Display server messages  and timestamp to see delays and latency issues
                    }
                } catch (IOException e) {
                    System.out.println("Connection closed.");
                }
            });
            listener.setPriority(Thread.MAX_PRIORITY);  // Makes sure listener has high priority to minimize input buffering
            listener.start();


            // Main loop to send messages to the server
            while (true) {
                String message = scanner.nextLine();
                if (message.equalsIgnoreCase("exit")) {
                    break;
                }
                out.println(message);
                System.out.println("[" + java.time.LocalTime.now() + "] Sent: " + message);

            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
