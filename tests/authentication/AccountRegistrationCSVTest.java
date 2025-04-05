package authentication;

import org.junit.*;
import java.io.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class AccountRegistrationCSVTest {

    private File accountsFile;

    @Before
    public void setUp() throws IOException {
        accountsFile = new File("accounts.csv");

        if (accountsFile.exists()) accountsFile.delete();

        accountsFile.createNewFile();

        // Write a test user (username,password,other1,MFA status)
        // Password is assumed to be plain since PasswordHasher is not mocked here
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(accountsFile))) {
            writer.write("testuser,hashedpass,other,disabled\n");
        }
    }
    @After
    public void tearDown() {
        if (accountsFile.exists()) accountsFile.delete();
        System.setIn(System.in);
    }

    @Test
    public void testSuccessfulLogin() {
        String username = "testuser";
        String plainPassword = "secret123";
        String storablePassword = PasswordHasher.generateStorablePassword(plainPassword);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(accountsFile))) {
            writer.write(username + "," + storablePassword + ",somevalue,disabled\n");
        } catch (IOException e) {
            fail("Failed to write to accounts.csv: " + e.getMessage());
        }
        String input = username + "\n" + plainPassword + "\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        Scanner scanner = new Scanner(System.in);
        UserLogin.login(scanner);
        boolean found = false;
        try (BufferedReader reader = new BufferedReader(new FileReader)) {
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

}

