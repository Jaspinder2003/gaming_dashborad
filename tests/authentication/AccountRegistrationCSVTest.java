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
    public void testLoadAccounts_EmptyFile() throws IOException {
        // Ensure the file exists but is empty
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("accounts.csv"))) {
            writer.write(""); // Clears the file
        }

        Map<String, String[]> accounts = AccountRegistrationCSV.loadAccounts();
        assertTrue("Accounts map should be empty for an empty file", accounts.isEmpty());
    }

    @Test
    public void testLoadAccounts_WithData() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(accountsFile))) {
            writer.write("john,hashed123,john@example.com\n");
        }
        Map<String, String[]> accounts = AccountRegistrationCSV.loadAccounts();
        assertEquals(1, accounts.size());
        assertArrayEquals(new String[]{"hashed123", "john@example.com"}, accounts.get("john"));
    }

    @Test
    public void testCreateNewAccount_Success() throws IOException {
        String input = String.join(System.lineSeparator(),
                "newuser",        // Username
                "ValidPass1",     // Password
                "ValidPass1",     // Confirm Password
                "new@example.com" // Email
        );

        System.setIn(new ByteArrayInputStream(input.getBytes()));
        Scanner scanner = new Scanner(System.in);

        AccountRegistrationCSV.createNewAccount(scanner);

        Map<String, String[]> accounts = AccountRegistrationCSV.loadAccounts();
        assertTrue(accounts.containsKey("newuser"));
        assertEquals("new@example.com", accounts.get("newuser")[1]);
    }

    @Test
    public void testCreateNewAccount_InvalidPassword() throws IOException {
        String input = String.join(System.lineSeparator(),
                "user2",           // Username
                "short",           // Invalid Password
                "short",           // Confirm Password
                "user2@example.com"// Email
        );

        System.setIn(new ByteArrayInputStream(input.getBytes()));
        Scanner scanner = new Scanner(System.in);

        AccountRegistrationCSV.createNewAccount(scanner);

        Map<String, String[]> accounts = AccountRegistrationCSV.loadAccounts();
        assertFalse(accounts.containsKey("user2")); // Should not be saved
    }

    @Test
    public void testCreateNewAccount_InvalidEmail() throws IOException {
        String input = String.join(System.lineSeparator(),
                "user3",
                "ValidPass1",
                "ValidPass1",
                "invalidemail" // Missing '@'
        );

        System.setIn(new ByteArrayInputStream(input.getBytes()));
        Scanner scanner = new Scanner(System.in);

        AccountRegistrationCSV.createNewAccount(scanner);

        Map<String, String[]> accounts = AccountRegistrationCSV.loadAccounts();
        assertFalse(accounts.containsKey("user3"));
    }

    @Test
    public void testCreateNewAccount_MismatchedPasswords() throws IOException {
        String input = String.join(System.lineSeparator(),
                "user4",
                "ValidPass1",
                "DifferentPass",     // Doesn't match
                "user4@example.com"
        );

        System.setIn(new ByteArrayInputStream(input.getBytes()));
        Scanner scanner = new Scanner(System.in);

        AccountRegistrationCSV.createNewAccount(scanner);

        Map<String, String[]> accounts = AccountRegistrationCSV.loadAccounts();
        assertFalse(accounts.containsKey("user4"));
    }

    @Test
    public void testMain_ExitsOnNo() {
        String input = "no\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        // Not asserting anything, just running it
        AccountRegistrationCSV.main(new String[]{});
    }

    @Test
    public void testCreateAccount_UsernameExists() throws IOException {
        // Create an account manually
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("accounts.csv"))) {
            writer.write("duplicateUser,hash,email@example.com\n");
        }

        String input = String.join(System.lineSeparator(),
                "duplicateUser",  // Username already in file
                "ValidPass1",
                "ValidPass1",
                "email@example.com"
        );

        System.setIn(new ByteArrayInputStream(input.getBytes()));
        Scanner scanner = new Scanner(System.in);

        AccountRegistrationCSV.createNewAccount(scanner);

        Map<String, String[]> accounts = AccountRegistrationCSV.loadAccounts();
        // Should still be only one user
        assertEquals(1, accounts.size());
    }

    @Test
    public void testCreateAccount_OnlyInvalidEmail() throws IOException {
        String input = String.join(System.lineSeparator(),
                "uniqueUser",       // Doesn't exist yet
                "ValidPass1",
                "ValidPass1",
                "@noPrefix.com"     // Invalid email (prefix empty)
        );

        System.setIn(new ByteArrayInputStream(input.getBytes()));
        Scanner scanner = new Scanner(System.in);

        AccountRegistrationCSV.createNewAccount(scanner);

        Map<String, String[]> accounts = AccountRegistrationCSV.loadAccounts();
        assertFalse(accounts.containsKey("uniqueUser"));
    }

}

