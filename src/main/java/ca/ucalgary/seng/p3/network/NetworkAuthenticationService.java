package ca.ucalgary.seng.p3.network;

import ca.ucalgary.seng.p3.server.authentication.PasswordHasher;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

public class NetworkAuthenticationService {


    public boolean login(String username, String password) {
        try (
                InputStream is = getClass().getClassLoader().getResourceAsStream("database/accounts.csv");
                BufferedReader reader = new BufferedReader(new InputStreamReader(is))
        ) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 2) continue;

                String storedUsername = parts[0].trim();
                String storedPassword = parts[1].trim();

                if (storedUsername.equals(username)) {
                    return PasswordHasher.verifyPassword(password, storedPassword);
                }
            }
        } catch (Exception e) {
            System.err.println("Login error: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }
}
