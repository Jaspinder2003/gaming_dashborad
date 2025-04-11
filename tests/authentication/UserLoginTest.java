package authentication;

import org.junit.*;
import java.io.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

// Tests for UserLogin
public class UserLoginTest {

    private File accountsFile;
    private File sessionFile;

    // Initialize test files before each test
    @Before
    public void setUp() throws IOException {
        accountsFile = new File("accounts.csv");
        sessionFile = new File("session.csv");

        if (accountsFile.exists()) accountsFile.delete(); // Delete if file already exists to start fresh
        if (sessionFile.exists()) sessionFile.delete();

        accountsFile.createNewFile(); // Create new files
        sessionFile.createNewFile();

        // Write a test user (username,password,email1,MFA status)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(accountsFile))) {
            writer.write("testuser,hashedpass,email,disabled\n");
        }
    }

    @After
    public void tearDown() { // remove files and reset input after each test
        if (accountsFile.exists()) accountsFile.delete();
        if (sessionFile.exists()) sessionFile.delete();
        System.setIn(System.in);
    }

    @Test
    public void testSuccessfulLogin() {
        // Simulate valid credentials
        String username = "testuser";
        String plainPassword = "secret123";
        String storablePassword = PasswordHasher.generateStorablePassword(plainPassword);
        // Write valid account info
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(accountsFile))) {
            writer.write(username + "," + storablePassword + ",somevalue,disabled\n");
        } catch (IOException e) {
            fail("Failed to write to accounts.csv: " + e.getMessage());
        }
        // Simulate user input
        String input = username + "\n" + plainPassword + "\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        Scanner scanner = new Scanner(System.in);
        UserLogin.login(scanner);
        // Check that username was added to session.csv
        boolean found = false;
        try (BufferedReader reader = new BufferedReader(new FileReader(sessionFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.equals(username)) {
                    found = true;
                    break;
                }
            }
        } catch (IOException e) {
            fail("Could not read session file: " + e.getMessage());
        }

        assertTrue("User should be logged in and written to session file", found);
    }

    @Test
    public void testLoadAccounts_EmptyFile() {
        // Make sure accounts.csv is truly empty
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(accountsFile))) {
            writer.write(""); // no content, not even a newline
        } catch (IOException e) {
            fail("Failed to create empty accounts.csv: " + e.getMessage());
        }

        // Now call loadAccounts
        Map<String, String> accounts = UserLogin.loadAccounts();

        assertTrue("Accounts map should be empty when accounts.csv is empty", accounts.isEmpty());
    }

    @Test
    public void testLoadAccounts_ValidEntries() throws IOException {
        // Write multiple valid accounts
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(accountsFile))) {
            writer.write("user1,password1,false\nuser2,password2,true\n");
        }
        // Check that data loads correctly
        Map<String, String> accounts = UserLogin.loadAccounts();
        assertEquals(2, accounts.size());
        assertEquals("password1", accounts.get("user1"));
        assertEquals("password2", accounts.get("user2"));
    }

    @Test
    public void testSaveSession() throws IOException {
        // Save a session and confirm file content
        UserLogin.saveSession("testUser");
        try (BufferedReader reader = new BufferedReader(new FileReader(sessionFile))) {
            assertEquals("testUser", reader.readLine());
        }
    }

    @Test
    public void testGuestLogin() throws IOException {
        // Perform guest login
        UserLogin.guestLogin();
        // Confirm guest session is saved
        try (BufferedReader reader = new BufferedReader(new FileReader(sessionFile))) {
            String guestEntry = reader.readLine();
            assertTrue(guestEntry.startsWith("Guest"));
        }
    }

    @Test
    public void testLogin_WithMFA_Successful() throws IOException, InterruptedException {
        // Setup user with MFA enabled
        String username = "user1";
        String password = "password1";
        String hashedPassword = PasswordHasher.generateStorablePassword(password);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("accounts.csv"))) {
            writer.write(username + "," + hashedPassword + ",user1@example.com,enabled\n");
        }
        // Redirect output to capture MFA code
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));
        // Prepare input/output pipes to simulate live input
        PipedOutputStream pipedOut = new PipedOutputStream();
        PipedInputStream pipedIn = new PipedInputStream(pipedOut);
        System.setIn(pipedIn);
        PrintWriter testInputWriter = new PrintWriter(pipedOut, true);
        // Start login
        Thread loginThread = new Thread(() -> UserLogin.login(new Scanner(System.in)));
        loginThread.start();
        // Simulate username and password input
        testInputWriter.println(username);
        testInputWriter.println(password);
        Thread.sleep(300); // Wait for MFA output
        String output = outContent.toString();
        String mfaCode = null;
        for (String line : output.split("\n")) {
            if (line.trim().startsWith("Your MFA code is:")) {
                mfaCode = line.trim().split(":")[1].trim();
                break;
            }
        }
        assertNotNull("MFA code was not found in output", mfaCode);
        // Submit MFA code
        testInputWriter.println(mfaCode);
        loginThread.join(1000);
        System.setOut(originalOut); // Restore original System.out
        try (BufferedReader reader = new BufferedReader(new FileReader("session.csv"))) { // Verify session file contains user
            String sessionUser = reader.readLine();
            assertEquals(username, sessionUser);
        }
    }



    @Test
    public void testIsMFAEnabled_enabled() throws IOException { 
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(accountsFile))) {
            writer.write("user1,password1,email1,enabled\n"); // Setup account with MFA enabled
        }
        assertTrue(UserLogin.isMFAEnabled("user1"));
    }

    @Test
    public void testIsMFAEnabled_disabled() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(accountsFile))) {
            writer.write("user1,password1,email1,disabled\n"); // Setup account with MFA disabled
        }
        assertFalse(UserLogin.isMFAEnabled("user1"));
    }

    @Test
    public void testMain_LoginOption() throws IOException {
        // Simulate a user account
        String username = "user1";
        String password = "Password1";

        // Hash the password before storing it in the accounts file
        String hashedPassword = PasswordHasher.generateStorablePassword(password);

        // Write the user details to the accounts file (including the hashed password)
        File accountsFile = new File("accounts.csv");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(accountsFile))) {
            writer.write(username + "," + hashedPassword + ",email@email,disabled\n");
        }

        // Simulate user input: choosing "login", entering username and password
        String simulatedInput = "login\n" + username + "\n" + password;
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        // Capture output by redirecting System.out to a ByteArrayOutputStream
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream));

        // Run the login method
        UserLogin.main(new String[]{});

        // Check if login was successful (based on output)
        String output = outputStream.toString().trim();
        assertTrue("Login should be successful!", output.contains("Login successful! Welcome, " + username + "."));

        // Clean up: delete the test files after running the test
        accountsFile.delete();
        new File("session.csv").delete();
    }
}
