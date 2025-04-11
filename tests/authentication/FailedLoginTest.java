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
        // Create a temporary accounts.csv with known users and hashed passwords.
        // This file is read by AccountRegistrationCSV.loadAccounts() inside FailedLogin.
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(CSV_FILE))) {
            // Use PasswordHasher to store the storable password.
            bw.write("user1," + PasswordHasher.generateStorablePassword("password1") + ",user1@example.com");
            bw.newLine();
            bw.write("user2," + PasswordHasher.generateStorablePassword("password2") + ",user2@example.com");
            bw.newLine();
        }
        failedLogin = new FailedLogin();
    }

    @After
    public void tearDown() {
        // Delete the temporary CSV file (or directory, if created by testConstructorExceptionHandling).
        File file = new File(CSV_FILE);
        if (file.exists()) {
            if (file.isDirectory()) {
                deleteDirectory(file);
            } else {
                file.delete();
            }
        }
    }

    // Helper method to delete a directory recursively.
    private void deleteDirectory(File directory) {
        File[] files = directory.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isDirectory()) {
                    deleteDirectory(f);
                } else {
                    f.delete();
                }
            }
        }
        directory.delete();
    }

    @Test
    public void testSuccessfulLogin() {
        FailedLogin.AuthResult result = failedLogin.authenticate("user1", "password1");
        assertTrue(result.isSuccess());
        assertTrue(result.getMessage().contains("Login successful"));
    }

    @Test
    public void testFailedLogin() {
        FailedLogin.AuthResult result = failedLogin.authenticate("user1", "wrongPass");
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Invalid credentials"));
    }

    @Test
    public void testInvalidCredentialsIncrementsAttempts() {
        // First wrong attempt
        FailedLogin.AuthResult firstAttempt = failedLogin.authenticate("user1", "wrongPass");
        assertFalse(firstAttempt.isSuccess());
        assertTrue(firstAttempt.getMessage().contains("4 attempt(s) left"));

        // Second wrong attempt
        FailedLogin.AuthResult secondAttempt = failedLogin.authenticate("user1", "wrongPass");
        assertFalse(secondAttempt.isSuccess());
        assertTrue(secondAttempt.getMessage().contains("3 attempt(s) left"));
    }

    @Test
    public void testLockAfterMaxAttempts() throws Exception {
        // Use up allowed attempts (except one) to approach the lock limit.
        for (int i = 0; i < getMaxAllowedAttempts() - 1; i++) {
            FailedLogin.AuthResult attempt = failedLogin.authenticate("user1", "wrongPass");
            assertFalse(attempt.isSuccess());
        }

        // Next attempt should lock the account.
        FailedLogin.AuthResult lockingAttempt = failedLogin.authenticate("user1", "wrongPass");
        assertFalse(lockingAttempt.isSuccess());
        assertTrue(lockingAttempt.getMessage().contains("Account locked"));
    }

    @Test
    public void testLockedAccountRefusal() throws Exception {
        // Lock the account first.
        for (int i = 0; i < getMaxAllowedAttempts(); i++) {
            failedLogin.authenticate("user1", "wrongPass");
        }

        // Even with correct password, the account should remain locked.
        FailedLogin.AuthResult lockedResult = failedLogin.authenticate("user1", "password1");
        assertFalse(lockedResult.isSuccess());
        assertTrue(lockedResult.getMessage().contains("Account locked"));
    }

    @Test
    public void testUnlockAccountAllowsLogin() throws Exception {
        // Lock the account first.
        for (int i = 0; i < getMaxAllowedAttempts(); i++) {
            failedLogin.authenticate("user1", "wrongPass");
        }

        // Unlock the account.
        assertTrue(failedLogin.unlockAccount("user1"));

        // Should be able to log in now.
        FailedLogin.AuthResult resultAfterUnlock = failedLogin.authenticate("user1", "password1");
        assertTrue(resultAfterUnlock.isSuccess());
    }

    @Test
    public void testNonexistentUser() {
        FailedLogin.AuthResult result = failedLogin.authenticate("noSuchUser", "anyPass");
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Invalid credentials"));
    }

    @Test
    public void testResetAttemptsAfterSuccessfulLogin() {
        // First wrong attempt.
        failedLogin.authenticate("user1", "wrongPass");

        // Then a successful login resets the failed attempts.
        FailedLogin.AuthResult successResult = failedLogin.authenticate("user1", "password1");
        assertTrue(successResult.isSuccess());

        // Next wrong attempt should show the full attempts remaining (reset counter).
        FailedLogin.AuthResult nextWrongAttempt = failedLogin.authenticate("user1", "wrongPass");
        // Assuming MAX_ALLOWED_ATTEMPTS is 5, after a reset it should show 4 attempt(s) left.
        assertTrue(nextWrongAttempt.getMessage().contains("4 attempt(s) left"));
    }

    @Test
    public void testUnlockNonexistentAccount() {
        // Attempt to unlock an account that doesn't exist.
        // According to the implementation, if there is no lock, unlockAccount returns false.
        boolean result = failedLogin.unlockAccount("nonexistentUser");
        assertFalse(result);
    }

    @Test
    public void testUnlockNonLockedAccount() {
        // Unlock an account that isn't locked.
        // Since user1 is not locked here, the method should return false.
        assertFalse(failedLogin.unlockAccount("user1"));
    }

    @Test
    public void testTimedUnlock() throws Exception {
        // Lock the account first.
        for (int i = 0; i < getMaxAllowedAttempts(); i++) {
            failedLogin.authenticate("user1", "wrongPass");
        }

        // Simulate time passing by modifying the lock expiry time directly.
        setLockExpiryTime("user1", System.currentTimeMillis() - 1000); // Set to past time.

        // Account should be automatically unlocked on the next authentication attempt.
        FailedLogin.AuthResult result = failedLogin.authenticate("user1", "password1");
        assertTrue(result.isSuccess());
    }

    @Test
    public void testMainMethod() {
        // Test the main method by providing standard input.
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
        // To simulate a locked account in the main() method,
        // supply a sequence of wrong passwords so that the account gets locked.
        int maxAttempts = getMaxAllowedAttempts();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < maxAttempts; i++) {
            sb.append("wrongPass\n");
        }
        String input = sb.toString();
        InputStream originalIn = System.in;
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try {
            System.setIn(new ByteArrayInputStream(input.getBytes()));
            System.setOut(new PrintStream(outputStream));

            FailedLogin.main("user1");

            String output = outputStream.toString();
            assertTrue("Output should contain 'Account locked'", output.contains("Account locked"));
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    public void testConstructorExceptionHandling() throws Exception {
        // Remove the current accounts file if it exists.
        File file = new File(CSV_FILE);
        if (file.exists()) {
            file.delete();
        }

        // Create a directory with the same name as the accounts file.
        File dir = new File(CSV_FILE);
        boolean dirCreated = dir.mkdir();
        assertTrue("Failed to create a directory for testing", dirCreated);

        try {
            // The constructor throws a RuntimeException
            RuntimeException exception = assertThrows(RuntimeException.class, () -> new FailedLogin());
            assertTrue(exception.getMessage().contains("Unable to load accounts"));
        } finally {
            // Clean up: delete the directory.
            if (dir.exists()) {
                dir.delete();
            }
        }
    }

    // Helper method to access the private MAX_ALLOWED_ATTEMPTS field via reflection.
    private int getMaxAllowedAttempts() throws Exception {
        Field field = FailedLogin.class.getDeclaredField("MAX_ALLOWED_ATTEMPTS");
        field.setAccessible(true);
        return (int) field.get(null);
    }

    // Helper method to set the lock expiry time for a specific user.
    private void setLockExpiryTime(String username, long expiryTime) throws Exception {
        Field lockedAccountsField = FailedLogin.class.getDeclaredField("lockedAccounts");
        lockedAccountsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Long> lockedAccounts = (Map<String, Long>) lockedAccountsField.get(failedLogin);
        lockedAccounts.put(username, expiryTime);
    }
}
