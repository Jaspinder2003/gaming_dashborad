
package ca.ucalgary.seng.p3.server;

import java.io.*;
import java.util.*;

public class AccountRegistrationCSV {
    private static final String FILE_NAME = "accounts.csv";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome!");

        System.out.println("Do you want to create a new account? (yes/no)");
        String response = scanner.nextLine();

        if (response.equalsIgnoreCase("yes")) {
            try {
                createNewAccount(scanner);
            } catch (IOException e) {
                System.out.println("Error accessing the database: " + e.getMessage());
            }
        } else {
            System.out.println("Exiting. Goodbye!");
        }

        scanner.close();
    }

    public static void createNewAccount(Scanner scanner) throws IOException {
        Map<String, String[]> accounts = loadAccounts();

        System.out.print("Enter Username: ");
        String username = scanner.nextLine();

        System.out.println("Password Requirements:");
        System.out.println("- 8+ characters");
        System.out.println("- 1 number, 1 capital letter");
        System.out.println("- No spaces");
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        System.out.print("Verify Password: ");
        String verifyPassword = scanner.nextLine();

        System.out.print("Enter Email that includes @: ");
        String email = scanner.nextLine();

        if (!accounts.containsKey(username) && isValidEmail(email) && isProperPassword(password) && password.equals(verifyPassword)) {
            saveAccount(username, password, email);
            System.out.println("Account created successfully! Please login.");
        } else if (accounts.containsKey(username)) {
            System.out.println("Error: Username already exists. Try again.");
        } else if (!isValidEmail(email)) {
            System.out.println("Error: Invalid Email Format. Try again.");
        } else if (!password.equals(verifyPassword)) {
            System.out.println("Error: Passwords Don't Match. Try again.");
        } else if (!isProperPassword(password)) {
            System.out.println("Error: Please Input Password that matches requirements");
        }
    }

    public static boolean isProperPassword(String password) {
        return password != null && password.length() >= 8 &&
               password.matches(".*\\d.*") &&
               password.matches(".*[A-Z].*") &&
               !password.contains(" ");
    }

    public static Map<String, String[]> loadAccounts() throws IOException {
        Map<String, String[]> accounts = new HashMap<>();
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            file.createNewFile();
            return accounts;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    accounts.put(parts[0], new String[]{parts[1], parts[2]});
                }
            }
        }

        return accounts;
    }

    public static boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) return false;
        String[] parts = email.split("@");
        return parts.length == 2 && !parts[0].isEmpty() && !parts[1].isEmpty();
    }

    public static void saveAccount(String username, String password, String email) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            String hashed_password = PasswordHasher.generateStorablePassword(password);
            bw.write(username + "," + hashed_password + "," + email);
            bw.newLine();
        }
    }

    public static boolean registerAccount(String username, String email, String hashedPassword) {
        try {
            Map<String, String[]> accounts = loadAccounts();
            if (accounts.containsKey(username)) {
                return false; // Username exists
            }

            try (FileWriter fw = new FileWriter(FILE_NAME, true);
                 BufferedWriter bw = new BufferedWriter(fw);
                 PrintWriter out = new PrintWriter(bw)) {
                out.println(username + "," + hashedPassword + "," + email);
                return true;
            }
        } catch (IOException e) {
            System.err.println("Error writing to CSV: " + e.getMessage());
            return false;
        }
    }
}
