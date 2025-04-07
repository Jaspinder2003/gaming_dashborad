
package ca.ucalgary.seng.p3.client.network;

import org.json.JSONObject;
import java.io.*;
import java.net.Socket;

public class NetworkAuthClient {

    public static AuthResult signUp(String username, String email, String password) {
        try (Socket socket = new Socket("localhost", 12345);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            JSONObject request = new JSONObject();
            request.put("type", "signup");
            request.put("username", username);
            request.put("email", email);
            request.put("password", password);

            out.println(request.toString());

            String responseStr = in.readLine();
            JSONObject response = new JSONObject(responseStr);

            boolean success = response.getBoolean("success");
            String message = response.getString("message");

            return new AuthResult(success, message);
        } catch (IOException e) {
            return new AuthResult(false, "Could not connect to server.");
        }
    }

    public static AuthResult authenticate(String username, String password) {
        try (Socket socket = new Socket("localhost", 12345);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            JSONObject request = new JSONObject();
            request.put("type", "auth");
            request.put("username", username);
            request.put("password", password);

            out.println(request.toString());

            String responseStr = in.readLine();
            JSONObject response = new JSONObject(responseStr);

            boolean success = response.getBoolean("success");
            String message = response.getString("message");

            return new AuthResult(success, message);
        } catch (IOException e) {
            return new AuthResult(false, "Could not connect to server.");
        }
    }

    public static class AuthResult {
        private final boolean success;
        private final String message;

        public AuthResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
    }
}
