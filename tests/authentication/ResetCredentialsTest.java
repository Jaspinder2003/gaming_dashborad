package authentication;

import org.junit.*;
import java.io.*;
import java.util.*;

import static authentication.ResetCredentials.generateOneTimeCode;
import static org.junit.Assert.*;

public class ResetCredentialsTest {
    private static final String TEST_FILE = "test_accounts.csv";
    private static final String EMPTY_FILE = "empty_accounts.csv";

    @Before
    public void setUp() throws IOException {
        // Ensure accounts.csv contains test data
        File file = new File("accounts.csv");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("testuser,OldPassword123,test@example.com\n");
            writer.write("user2,Password456,user2@example.com\n");
        }
        new File(EMPTY_FILE).createNewFile();
    }

    @After
    public void tearDown() {
        // Delete the test file to clean up after the test
        new File("accounts.csv").delete();
        new File(EMPTY_FILE).delete();
    }

    @Test
    public void testIsValidPassword() {
        assertTrue(authentication.ResetCredentials.isValidPassword("Strong1Password"));
        assertFalse(authentication.ResetCredentials.isValidPassword("weak"));
        assertFalse(authentication.ResetCredentials.isValidPassword("NoNumberHere"));
        assertFalse(authentication.ResetCredentials.isValidPassword("nospaces123"));
        assertFalse(authentication.ResetCredentials.isValidPassword("12345678"));
    }

    @Test
    public void testIsUsernameTaken() {
        List<String[]> accounts = Arrays.asList(
                new String[]{"testuser", "password", "test@example.com"},
                new String[]{"user2", "password", "user2@example.com"}
        );
        assertTrue(authentication.ResetCredentials.isUsernameTaken(accounts, "testuser"));
        assertFalse(authentication.ResetCredentials.isUsernameTaken(accounts, "newuser"));
    }

    @Test
    public void testLoadAccounts() {
        List<String[]> accounts = authentication.ResetCredentials.loadAccounts();
        assertNotNull(accounts);
        assertFalse(accounts.isEmpty());
        assertEquals(2, accounts.size());
    }

    @Test
    public void testSaveAccounts() {
        List<String[]> accounts = new ArrayList<>();
        accounts.add(new String[]{"newuser", "NewPass123", "new@example.com"});
        authentication.ResetCredentials.saveAccounts(accounts);

        List<String[]> loadedAccounts = authentication.ResetCredentials.loadAccounts();
        assertEquals(1, loadedAccounts.size());
        assertEquals("newuser", loadedAccounts.get(0)[0]);
    }

    @Test
    public void testFindAccountByEmail() {
        List<String[]> accounts = authentication.ResetCredentials.loadAccounts();
        String[] account = authentication.ResetCredentials.findAccountByEmail(accounts, "test@example.com");
        assertNotNull(account);
        assertEquals("testuser", account[0]);
        assertEquals("OldPassword123", account[1]);
        assertNull(authentication.ResetCredentials.findAccountByEmail(accounts, "nonexistent@example.com"));
    }

    @Test
    public void testGenerateOneTimeCode() {
        String code = generateOneTimeCode(6);
        assertEquals(6, code.length());
        assertTrue(code.matches("\\d{6}"));
    }


    @Test
    public void testResetPasswordInvalidEmail() {
        Scanner scanner = new Scanner(new ByteArrayInputStream("invalid@example.com\n".getBytes()));
        authentication.ResetCredentials.resetPassword(scanner);
    }

    @Test
    public void testVerifyEmailWithCode() {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outputStream));

        Scanner scanner = new Scanner(new ByteArrayInputStream("wrong\nwrong\nwrong\n".getBytes()));
        boolean result = authentication.ResetCredentials.verifyEmailWithCode(scanner, "test@example.com");

        System.setOut(originalOut);
        assertFalse(result);
    }

    @Test
    public void testGenerateOneTimeCodeLengthVariations() {
        for (int length : new int[]{4, 6, 8, 10}) {
            String code = authentication.ResetCredentials.generateOneTimeCode(length);
            assertEquals(length, code.length());
            assertTrue(code.matches("\\d{" + length + "}"));
        }
    }

    @Test
    public void testResetUsernameTaken() {
        String input = String.join("\n",
                "test@example.com",  // existing email
                "000000",            // correct code (assume it's the code)
                "user2",             // already taken username
                "newuniqueuser"      // valid new username
        ) + "\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));

        // Override verification method for testing (mock)
        new PrintStream(new OutputStream() {
            public void write(int b) {
            }
        });

        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(new ByteArrayOutputStream())); // Mute system output

        authentication.ResetCredentials.resetUsername(scanner);

        System.setOut(originalOut);
    }

    @Test
    public void testFindAccountByEmailCaseInsensitive() {
        List<String[]> accounts = authentication.ResetCredentials.loadAccounts();
        String[] account = authentication.ResetCredentials.findAccountByEmail(accounts, "TEST@EXAMPLE.COM");
        assertNotNull(account);
        assertEquals("testuser", account[0]);
    }
    @Test
    public void testIsValidPasswordWithSpecialChars() {
        assertTrue(authentication.ResetCredentials.isValidPassword("P@ssw0rd123"));
        assertTrue(authentication.ResetCredentials.isValidPassword("A1!@#$%^&*()"));
    }
    @Test
    public void testResetUsernameWithMultipleTakenAttempts() {
        String input = String.join("\n",
                "test@example.com",    // Email
                "000000",              // Fake code (simulate correct input)
                "user2",               // Taken username
                "testuser",            // Also taken
                "uniqueUsername123"    // Finally unique
        ) + "\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));

        // Mute console
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(new ByteArrayOutputStream()));

        // Replace the verification step to always succeed (mock manually if needed)
        authentication.ResetCredentials.resetUsername(scanner);

        System.setOut(originalOut);
    }
    @Test
    public void testLoadAccountsWithIncompleteData() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("accounts.csv"))) {
            writer.write("incomplete_line\n");
            writer.write("user2,Password123,user2@example.com\n");
        }

        List<String[]> accounts = authentication.ResetCredentials.loadAccounts();
        assertEquals(1, accounts.size()); // Should skip malformed entry
        assertEquals("user2", accounts.get(0)[0]);
    }
    @Test
    public void testLoadEmptyAccountFile() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("accounts.csv"))) {
            writer.write(""); // Empty file
        }

        List<String[]> accounts = authentication.ResetCredentials.loadAccounts();
        assertNotNull(accounts);
        assertTrue(accounts.isEmpty());
    }
    @Test
    public void testResetPasswordWithMultipleInvalidAttempts() {
        String input = String.join("\n",
                "test@example.com",        // Email
                "000000",                  // Code (assumed valid)
                "short",                   // Invalid
                "NoDigitsHere",            // Invalid
                "ValidPass1"               // Valid
        ) + "\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));

        // Mute console output
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(new ByteArrayOutputStream()));

        authentication.ResetCredentials.resetPassword(scanner);

        System.setOut(originalOut);
    }
    @Test
    public void testGenerateMultipleCodesAreDifferent() {
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            codes.add(authentication.ResetCredentials.generateOneTimeCode(6));
        }
        assertTrue("Codes should be mostly unique", codes.size() > 90);
    }
    @Test
    public void testResetPasswordWithMissingFile() {
        File file = new File("accounts.csv");
        if (file.exists()) file.delete(); // Ensure it doesn't exist

        Scanner scanner = new Scanner(new ByteArrayInputStream("test@example.com\n".getBytes()));
        authentication.ResetCredentials.resetPassword(scanner); // Should handle gracefully
    }
}
