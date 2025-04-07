
// === MODIFIED ClientHandler.java ===

package server;

import ca.ucalgary.seng.p3.server.FailedLogin;
import org.json.JSONObject;
import java.io.*;
import java.net.Socket;


public class ClientHandler implements Runnable {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private ChatRoom chatRoom;

    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    public ClientHandler(Socket socket, ChatRoom chatRoom) {
        this.socket = socket;
        this.chatRoom = chatRoom;
        try {
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.out = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                System.out.println("[SERVER] Received from " + socket.getRemoteSocketAddress() + ": " + line);

                JSONObject msg = new JSONObject(line);
                String type = msg.optString("type");

                switch (type) {
                    case "signup" -> {
                        String username = msg.getString("username");
                        String email = msg.getString("email");
                        String password = msg.getString("password");

                        System.out.println("[SERVER] Signup request received for: " + username);

                        String hashedPassword = ca.ucalgary.seng.p3.server.PasswordHasher.generateStorablePassword(password);
                        System.out.println("[SERVER] Password hashed: " + hashedPassword);

                        boolean success = ca.ucalgary.seng.p3.server.AccountRegistrationCSV.registerAccount(username, email, hashedPassword);
                        System.out.println("[SERVER] Account saved to CSV: " + success);

                        JSONObject response = new JSONObject();
                        response.put("success", success);
                        response.put("message", success ? "Signup successful!" : "Username already exists.");
                        out.println(response.toString());

                        System.out.println("[SERVER] Sent response to client: " + response);
                    }

                    case "auth" -> {
                        String username = msg.getString("username");
                        String password = msg.getString("password");

                        FailedLogin loginManager = FailedLogin.getInstance();
                        FailedLogin.AuthResult result = loginManager.authenticate(username, password);

                        JSONObject response = new JSONObject();
                        response.put("type", "auth_response");
                        response.put("success", result.isSuccess());
                        response.put("message", result.getMessage());

                        String responseStr = response.toString();
                        out.println(responseStr);
                        System.out.println("[SERVER] Sent to " + socket.getRemoteSocketAddress() + ": " + responseStr);
                    }
                    default -> {
                        System.out.println("[SERVER] Unknown message type: " + type);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
