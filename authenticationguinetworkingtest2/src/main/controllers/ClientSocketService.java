package main.controllers;

import com.google.gson.Gson;
import server.AuthMessage;
import server.Message;

import java.io.*;
import java.net.Socket;

public class ClientSocketService {
    private static final String HOST = "localhost";
    private static final int PORT = 12345;

    public static Message sendAuthRequest(AuthMessage authMessage) {
        Gson gson = new Gson();
        try (Socket socket = new Socket(HOST, PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            String jsonRequest = gson.toJson(authMessage);
            out.println(jsonRequest);

            String jsonResponse = in.readLine();
            return gson.fromJson(jsonResponse, Message.class);

        } catch (IOException e) {
            e.printStackTrace();
            Message error = new Message("auth", "server", "Unable to connect to server.");
            error.setStatus("error");
            return error;
        }
    }
}
