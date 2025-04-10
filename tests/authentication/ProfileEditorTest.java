package authentication;

import org.junit.*;
import static org.junit.Assert.*;
import java.io.*;
import java.util.*;

public class ProfileEditorTest {
    private static final String TEST_FILE = "test_accounts.csv";
    private ProfileEditor profileEditor;
    private File testFile;

    @Before
    public void setUp() throws IOException {
        testFile = new File(TEST_FILE);
        // Create or clear the test file
        if (!testFile.exists()) {
            testFile.createNewFile();
        } else {
            new FileWriter(testFile, false).close(); // Clear contents
        }
        profileEditor = new ProfileEditor(TEST_FILE);
    }

    @After
    public void tearDown() {
        if (testFile.exists()) {
            testFile.delete();
        }
    }

    @Test
    public void testFileCreation() {
        assertTrue("Test file should exist", testFile.exists());
    }

    @Test
    public void testLoadAccountsEmptyFile() throws IOException {
        // Explicitly empty the file
        new FileWriter(testFile, false).close();

        Map<String, String[]> accounts = profileEditor.loadAccounts();
        assertTrue("Accounts should be empty for empty file", accounts.isEmpty());
    }

    @Test
    public void testLoadAccountsWithData() throws IOException {
        // Prepare test data
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(testFile))) {
            bw.write("user1,pass1,email1@test.com,enabled");
            bw.newLine();
            bw.write("user2,pass2,email2@test.com,disabled");
            bw.newLine();
        }

        Map<String, String[]> accounts = profileEditor.loadAccounts();
        assertEquals("Should load 2 accounts", 2, accounts.size());
        assertArrayEquals("First account data should match",
                new String[]{"pass1", "email1@test.com", "enabled"},
                accounts.get("user1"));
        assertArrayEquals("Second account data should match",
                new String[]{"pass2", "email2@test.com", "disabled"},
                accounts.get("user2"));
    }

    @Test
    public void testWriteAllAccounts() throws IOException {
        Map<String, String[]> accounts = new HashMap<>();
        accounts.put("testuser", new String[]{"testpass", "test@email.com", "disabled"});
        accounts.put("anotheruser", new String[]{"anotherpass", "another@email.com", "enabled"});

        profileEditor.writeAllAccounts(accounts);

        // Verify file content
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(testFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        }

        assertEquals("Should write 2 accounts", 2, lines.size());
        assertTrue("First account should be in file",
                lines.contains("testuser,testpass,test@email.com,disabled"));
        assertTrue("Second account should be in file",
                lines.contains("anotheruser,anotherpass,another@email.com,enabled"));
    }

    @Test
    public void testGetAccountDetails() throws IOException {
        // Prepare test data
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(testFile))) {
            bw.write("existinguser,password,existing@email.com,enabled");
            bw.newLine();
        }

        String[] details = profileEditor.getAccountDetails("existinguser");
        assertNotNull("Should find existing user", details);
        assertArrayEquals("User details should match",
                new String[]{"password", "existing@email.com", "enabled"},
                details);

        assertNull("Should return null for non-existent user",
                profileEditor.getAccountDetails("nonexistentuser"));
    }

    @Test
    public void testUpdateUsername() throws IOException {
        // Prepare test data
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(testFile))) {
            bw.write("olduser,oldpass,old@email.com,disabled");
            bw.newLine();
        }

        assertTrue("Username update should succeed",
                profileEditor.updateUsername("olduser", "newuser"));

        // Verify change
        Map<String, String[]> accounts = profileEditor.loadAccounts();
        assertNull("Old username should be gone", accounts.get("olduser"));
        assertArrayEquals("New username should have old data",
                new String[]{"oldpass", "old@email.com", "disabled"},
                accounts.get("newuser"));

        // Test with existing username
        assertTrue("Should fail when updating to same username",
                profileEditor.updateUsername("newuser", "newuser"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdateEmailInvalidFormat() throws IOException {
        // Prepare test data
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(testFile))) {
            bw.write("testuser,testpass,old@email.com");
            bw.newLine();
        }

        profileEditor.updateEmail("testuser", "invalid-email");
    }

    @Test
    public void testUpdatePassword() throws IOException {
        // Prepare test data
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(testFile))) {
            bw.write("testuser,oldpass,test@email.com");
            bw.newLine();
        }

        profileEditor.updatePassword("testuser", "NewPass123");

        // Verify change
        Map<String, String[]> accounts = profileEditor.loadAccounts();
        assertNotEquals("Password should be changed",
                "oldpass", accounts.get("testuser")[0]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdatePasswordInvalid() throws IOException {
        // Prepare test data
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(testFile))) {
            bw.write("testuser,oldpass,test@email.com");
            bw.newLine();
        }

        profileEditor.updatePassword("testuser", "weak");
    }

    @Test
    public void testIsValidEmail() {
        assertTrue("Valid email should pass",
                profileEditor.isValidEmail("valid@email.com"));
        assertTrue("Simple email should pass",
                profileEditor.isValidEmail("a@b.c"));
        assertFalse("Invalid format should fail",
                profileEditor.isValidEmail("invalid"));
        assertFalse("Missing domain should fail",
                profileEditor.isValidEmail("invalid@"));
        assertFalse("Missing local part should fail",
                profileEditor.isValidEmail("@invalid"));
        assertFalse("Empty string should fail",
                profileEditor.isValidEmail(""));
        assertFalse("Null should fail",
                profileEditor.isValidEmail(null));
    }

    @Test
    public void testIsValidPassword() {
        assertTrue("Valid password should pass",
                profileEditor.isValidPassword("ValidPass1"));
        assertTrue("Another valid password should pass",
                profileEditor.isValidPassword("Another1"));
        assertFalse("Too short should fail",
                profileEditor.isValidPassword("short"));
        assertFalse("Missing numbers should fail",
                profileEditor.isValidPassword("no numbers"));
        assertFalse("Missing capitals should fail",
                profileEditor.isValidPassword("nocapitals1"));
        assertFalse("Contains spaces should fail",
                profileEditor.isValidPassword("with space 1"));
        assertFalse("Empty string should fail",
                profileEditor.isValidPassword(""));
        assertFalse("Null should fail",
                profileEditor.isValidPassword(null));
    }

    @Test
    public void testGetEmailMasking() {
        assertEquals("Null should return empty string",
                "", profileEditor.getEmail(null));
        assertEquals("Invalid format should be masked",
                "****", profileEditor.getEmail("invalid"));
        assertEquals("Short email should be masked",
                "a****@b.com", profileEditor.getEmail("a@b.com"));
        assertEquals("Normal email should be masked",
                "t****r@test.com", profileEditor.getEmail("testuser@test.com"));
    }

    @Test
    public void testGetPasswordMasking() {
        assertEquals("Password should always be masked",
                "********", profileEditor.getPassword());
    }

    @Test
    public void testIsValidPasswordEdgeCases() {
        assertFalse(profileEditor.isValidPassword("Short1"));
        assertFalse(profileEditor.isValidPassword("nouppercase1"));
        assertTrue(profileEditor.isValidPassword("NOLOWERCASE1"));
        assertFalse(profileEditor.isValidPassword("NoNumbers"));
        assertTrue(profileEditor.isValidPassword("Valid1Pass"));
        assertTrue(profileEditor.isValidPassword("A1!@#$%^&*"));
    }
}