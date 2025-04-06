
package server;

import ca.ucalgary.seng.p3.server.authentication.PasswordHasher;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class AuthenticationService {
    private static final String ACCOUNTS_FILE = "accounts.csv";
    private final Map<String, String> userPasswords = new HashMap<>();

    public AuthenticationService() {
        loadAccounts();
    }

    private void loadAccounts() {
        try (BufferedReader reader = new BufferedReader(new FileReader(ACCOUNTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",", -1);
                if (fields.length >= 2) {
                    String username = fields[0].trim();
                    String passwordHash = fields[1].trim();
                    userPasswords.put(username, passwordHash);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading accounts.csv: " + e.getMessage());
        }
    }

    public boolean login(String username, String password) {
        if (!userPasswords.containsKey(username)) return false;
        String stored = userPasswords.get(username);
        return PasswordHasher.verifyPassword(password, stored);
    }

    public boolean signup(String username, String password) {
        if (userPasswords.containsKey(username)) return false;

        String stored = PasswordHasher.generateStorablePassword(password);
        try (FileWriter fw = new FileWriter(ACCOUNTS_FILE, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            out.println(username + "," + stored + ",,enabled");
        } catch (IOException e) {
            return false;
        }

        userPasswords.put(username, stored);
        return true;
    }
}
