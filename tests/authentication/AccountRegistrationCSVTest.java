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
    public void testCreateNewAccount_Success() throws Exception {
        String userInput = String.join(System.lineSeparator(),
                "newuser",
                "ValidPass1",
                "ValidPass1",
                "new@example.com"
        );

        System.setIn(new ByteArrayInputStream(userInput.getBytes()));
        Scanner scanner = new Scanner(System.in);

        AccountRegistrationCSV.createNewAccount(scanner);

        Map<String, String[]> accounts = AccountRegistrationCSV.loadAccounts();
        assertTrue(accounts.containsKey("newuser"));
    }



}

