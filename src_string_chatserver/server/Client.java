package main.java.server;

import com.google.gson.Gson;

import java.util.Scanner;

public class Client {
    private static final Gson gson = new Gson();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter your username: ");
        String username = scanner.nextLine().trim();

        while (true) {
            System.out.print("Enter message: ");
            String content = scanner.nextLine().trim();
            if (content.equalsIgnoreCase("exit")) {
                System.out.println("Exiting...");
                break;
            }

            Message msg = new Message("chat", username, content);
            String json = gson.toJson(msg);

            // Simulate sending the message
            System.out.println("Sending JSON to server:");
            System.out.println(json);
        }
    }
}
