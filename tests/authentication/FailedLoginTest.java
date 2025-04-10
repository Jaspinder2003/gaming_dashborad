package authentication;

import static org.junit.Assert.*;
import org.junit.*;
import java.io.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class FailedLoginTest {
    private static final String CSV_FILE = "accounts.csv";
    private FailedLogin failedLogin;

    @Before
    public void setUp() throws IOException {
        // Create a temporary accounts.csv with known users and hashed passwords
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(CSV_FILE))) {
            // Store correctly hashed passwords using the actual PasswordHasher
            bw.write("user1," + PasswordHasher.generateStorablePassword("password1") + ",user1@example.com");
            bw.newLine();
            bw.write("user2," + PasswordHasher.generateStorablePassword("password2") + ",user2@example.com");
            bw.newLine();
        }
        failedLogin = new FailedLogin();
    }

    @After
    public void tearDown() {
        // Delete the temporary CSV file
        new File(CSV_FILE).delete();
    }

    @Test
    public void testSuccessfulLogin() {
        AuthResult result = failedLogin.authenticate("user1", "password1");
        assertTrue(result.isSuccess());
        assertTrue(result.getMessage().contains("Login successful"));
    }

    @Test
    public void testFailedLogin() {
        AuthResult result = failedLogin.authenticate("user1", "wrongPass");
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Invalid credentials"));
    }

    @Test
    public void testInvalidCredentialsIncrementsAttempts() {
        // First attempt
        AuthResult firstAttempt = failedLogin.authenticate("user1", "wrongPass");
        assertFalse(firstAttempt.isSuccess());
        assertTrue(firstAttempt.getMessage().contains("4 attempt(s) left"));

        // Second attempt
        AuthResult secondAttempt = failedLogin.authenticate("user1", "wrongPass");
        assertFalse(secondAttempt.isSuccess());
        assertTrue(secondAttempt.getMessage().contains("3 attempt(s) left"));
    }

    @Test
    public void testLockAfterMaxAttempts() throws Exception {
        // Use up all attempts
        for (int i = 0; i < getMaxAllowedAttempts() - 1; i++) {
            AuthResult attempt = failedLogin.authenticate("user1", "wrongPass");
            assertFalse(attempt.isSuccess());
        }

        // Next attempt should lock the account
        AuthResult lockingAttempt = failedLogin.authenticate("user1", "wrongPass");
        assertFalse(lockingAttempt.isSuccess());
        assertTrue(lockingAttempt.getMessage().contains("Account locked"));
    }

    @Test
    public void testLockedAccountRefusal() throws Exception {
        // Lock the account first
        for (int i = 0; i < getMaxAllowedAttempts(); i++) {
            failedLogin.authenticate("user1", "wrongPass");
        }

        // Even with correct password, should be rejected
        AuthResult lockedResult = failedLogin.authenticate("user1", "password1");
        assertFalse(lockedResult.isSuccess());
        assertTrue(lockedResult.getMessage().contains("Account locked"));
    }

    @Test
    public void testUnlockAccountAllowsLogin() throws Exception {
        // Lock the account first
        for (int i = 0; i < getMaxAllowedAttempts(); i++) {
            failedLogin.authenticate("user1", "wrongPass");
        }

        // Unlock account using the implementation's method
        assertTrue(failedLogin.unlockAccount("user1"));

        // Should be able to login now
        AuthResult resultAfterUnlock = failedLogin.authenticate("user1", "password1");
        assertTrue(resultAfterUnlock.isSuccess());
    }

    @Test
    public void testNonexistentUser() {
        AuthResult result = failedLogin.authenticate("noSuchUser", "anyPass");
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Invalid credentials"));
    }

    @Test
    public void testResetAttemptsAfterSuccessfulLogin() {
        // First wrong attempt
        failedLogin.authenticate("user1", "wrongPass");

        // Then successful login
        AuthResult successResult = failedLogin.authenticate("user1", "password1");
        assertTrue(successResult.isSuccess());

        // Next wrong attempt should show 4 attempts left (reset counter)
        AuthResult nextWrongAttempt = failedLogin.authenticate("user1", "wrongPass");
        assertTrue(nextWrongAttempt.getMessage().contains("4 attempt(s) left"));
    }

    @Test
    public void testUnlockNonexistentAccount() {
        // Attempt to unlock account that doesn't exist
        boolean result = failedLogin.unlockAccount("nonexistentUser");
        // The implementation returns true for any unlockAccount call
        assertTrue(result);
    }

    @Test
    public void testUnlockNonLockedAccount() {
        // Unlock account that isn't locked
        assertTrue(failedLogin.unlockAccount("user1"));
    }

    @Test
    public void testTimedUnlock() throws Exception {
        // Lock the account first
        for (int i = 0; i < getMaxAllowedAttempts(); i++) {
            failedLogin.authenticate("user1", "wrongPass");
        }

        // Simulate time passing by modifying the lock expiry time directly
        setLockExpiryTime("user1", System.currentTimeMillis() - 1000); // Setting to past time

        // Account should be automatically unlocked on next authentication attempt
        AuthResult result = failedLogin.authenticate("user1", "password1");
        assertTrue(result.isSuccess());
    }

    @Test
    public void testMainMethod() {
        // Test coverage for main method by providing standard input
        String input = "password1\n";
        InputStream originalIn = System.in;
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try {
            System.setIn(new ByteArrayInputStream(input.getBytes()));
            System.setOut(new PrintStream(outputStream));

            FailedLogin.main("user1");

            String output = outputStream.toString();
            assertTrue(output.contains("Login successful"));
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    public void testMainMethodWithLocking() throws Exception {
        // Lock the account first
        for (int i = 0; i < getMaxAllowedAttempts(); i++) {
            failedLogin.authenticate("user1", "wrongPass");
        }

        // Test that main method handles locked accounts
        String input = "password1\n";
        InputStream originalIn = System.in;
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try {
            System.setIn(new ByteArrayInputStream(input.getBytes()));
            System.setOut(new PrintStream(outputStream));

            FailedLogin.main("user1");

            String output = outputStream.toString();
            assertTrue(output.contains("Account locked"));
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    public void testConstructorExceptionHandling() throws Exception {
        // Rename the accounts file temporarily to cause an IOException
        File original = new File(CSV_FILE);
        File renamed = new File(CSV_FILE + ".bak");
        original.renameTo(renamed);

        try {
            // Should throw RuntimeException with message about unable to load accounts
            Exception exception = assertThrows(RuntimeException.class, FailedLogin::new);
            assertTrue(exception.getMessage().contains("Unable to load accounts"));
        } finally {
            // Restore the file
            renamed.renameTo(original);
        }
    }

    // Helper methods for the tests

    private int getMaxAllowedAttempts() throws Exception {
        Field field = FailedLogin.class.getDeclaredField("MAX_ALLOWED_ATTEMPTS");
        field.setAccessible(true);
        return (int) field.get(null);
    }

    private void setLockExpiryTime(String username, long expiryTime) throws Exception {
        // Use reflection to access and modify private fields
        Field lockedAccountsField = FailedLogin.class.getDeclaredField("lockedAccounts");
        lockedAccountsField.setAccessible(true);
        Map<String, Long> lockedAccounts =
                (Map<String, Long>) lockedAccountsField.get(failedLogin);
        lockedAccounts.put(username, expiryTime);
    }

    // Additional helper to easily get the AuthResult class for testing
    private static class AuthResult extends FailedLogin.AuthResult {
        public AuthResult(boolean success, String message) {
            super(success, message);
        }
    }
}