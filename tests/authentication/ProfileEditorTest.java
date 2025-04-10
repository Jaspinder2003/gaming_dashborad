package authentication;

import org.junit.*;
import static org.junit.Assert.*;
import java.io.*;
import java.util.*;

/**
 * Test cases for profile editor class
 */
public class ProfileEditorTest {
    private static final String TEST_FILE = "test_accounts.csv";
    private ProfileEditor profileEditor;
    private File testFile;

    @Before
    public void setUp() throws IOException { //Sets up a file for testing purposes
        testFile = new File(TEST_FILE);
        if (testFile.exists()) {
            new FileWriter(testFile, false).close();
        } else {
            testFile.createNewFile();
        }
        profileEditor = new ProfileEditor(TEST_FILE);
    }

    @After
    public void tearDown() { //deletes the file
        if (testFile.exists()) {
            testFile.delete();
        }
    }



    @Test
    public void testConstructorWithDefaultFilename() { //tests if constructor initializes
        ProfileEditor editor = new ProfileEditor();
        assertNotNull(editor);
    }

    @Test
    public void testConstructorWithCustomFilename() { //tests constructor with filename
        ProfileEditor editor = new ProfileEditor("custom_accounts.csv");
        assertNotNull(editor);
        new File("custom_accounts.csv").delete(); // Cleanup
    }

    @Test
    public void testLoadAccountsEmptyFile() throws IOException {
        Map<String, String[]> accounts = profileEditor.loadAccounts();
        assertTrue(accounts.isEmpty());
    }

    @Test
    public void testLoadAccountsWithData() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(testFile))) {
            bw.write("user1,pass1,email1@test.com,enabled");
            bw.newLine();
            bw.write("user2,pass2,email2@test.com,disabled");
        }

        Map<String, String[]> accounts = profileEditor.loadAccounts();
        assertEquals(2, accounts.size());
        assertArrayEquals(new String[]{"pass1", "email1@test.com", "enabled"}, accounts.get("user1"));
        assertArrayEquals(new String[]{"pass2", "email2@test.com", "disabled"}, accounts.get("user2"));
    }

    @Test
    public void testWriteAllAccounts() throws IOException {
        Map<String, String[]> accounts = new HashMap<>();
        accounts.put("testuser", new String[]{"testpass", "test@email.com", "disabled"});
        accounts.put("anotheruser", new String[]{"anotherpass", "another@email.com", "enabled"});

        profileEditor.writeAllAccounts(accounts);

        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(testFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        }

        assertEquals(2, lines.size());
        assertTrue(lines.contains("testuser,testpass,test@email.com,disabled"));
        assertTrue(lines.contains("anotheruser,anotherpass,another@email.com,enabled"));
    }

    @Test
    public void testGetAccountDetails() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(testFile))) {
            bw.write("existinguser,password,existing@email.com,enabled");
        }

        String[] details = profileEditor.getAccountDetails("existinguser");
        assertNotNull(details);
        assertArrayEquals(new String[]{"password", "existing@email.com", "enabled"}, details);

        assertNull(profileEditor.getAccountDetails("nonexistentuser"));
    }

    @Test
    public void testUpdateUsername() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(testFile))) {
            bw.write("olduser,oldpass,old@email.com,disabled");
        }

        assertTrue(profileEditor.updateUsername("olduser", "newuser"));

        Map<String, String[]> accounts = profileEditor.loadAccounts();
        assertNull(accounts.get("olduser"));
        assertArrayEquals(new String[]{"oldpass", "old@email.com", "disabled"}, accounts.get("newuser"));

        assertTrue(profileEditor.updateUsername("newuser", "newuser"));
    }

    @Test
    public void testUpdateEmail() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(testFile))) {
            bw.write("testuser,testpass,old@email.com,disabled");
        }

        profileEditor.updateEmail("testuser", "new@email.com");

        Map<String, String[]> accounts = profileEditor.loadAccounts();
        assertEquals("new@email.com", accounts.get("testuser")[1]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdateEmailInvalid() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(testFile))) {
            bw.write("testuser,testpass,old@email.com");
        }

        profileEditor.updateEmail("testuser", "invalid-email");
    }

    @Test
    public void testUpdatePassword() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(testFile))) {
            bw.write("testuser,oldpass,test@email.com,disabled");
        }

        profileEditor.updatePassword("testuser", "NewPass123");

        Map<String, String[]> accounts = profileEditor.loadAccounts();
        assertNotEquals("oldpass", accounts.get("testuser")[0]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdatePasswordInvalid() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(testFile))) {
            bw.write("testuser,oldpass,test@email.com");
        }

        profileEditor.updatePassword("testuser", "weak");
    }


    @Test
    public void testIsValidEmail() {
        assertTrue(profileEditor.isValidEmail("valid@email.com"));
        assertTrue(profileEditor.isValidEmail("a@b.c"));
        assertFalse(profileEditor.isValidEmail("invalid"));
        assertFalse(profileEditor.isValidEmail("invalid@"));
        assertFalse(profileEditor.isValidEmail("@invalid"));
        assertFalse(profileEditor.isValidEmail(""));
        assertFalse(profileEditor.isValidEmail(null));
    }

    @Test
    public void testIsValidPassword() {
        assertTrue(profileEditor.isValidPassword("ValidPass1"));
        assertTrue(profileEditor.isValidPassword("Another1"));
        assertFalse(profileEditor.isValidPassword("short"));
        assertFalse(profileEditor.isValidPassword("no numbers"));
        assertTrue(profileEditor.isValidPassword("NOCAPITALS1"));
        assertFalse(profileEditor.isValidPassword("with space 1"));
        assertFalse(profileEditor.isValidPassword(""));
        assertFalse(profileEditor.isValidPassword(null));
    }


    @Test
    public void testGetPasswordMasking() {
        assertEquals("********", profileEditor.getPassword());
    }

    @Test
    public void testGetEmailMasking() {
        assertEquals("", profileEditor.getEmail(null));
        assertEquals("****", profileEditor.getEmail("invalid"));
        assertEquals("a****@b.com", profileEditor.getEmail("a@b.com"));
        assertEquals("t****r@test.com", profileEditor.getEmail("testuser@test.com"));
    }



    @Test
    public void testLoadAccountsCorruptedData() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(testFile))) {
            bw.write("user1,pass1"); // Incomplete line
            bw.newLine();
            bw.write(""); // Empty line
            bw.newLine();
            bw.write("user2,pass2,email2@test.com,enabled"); // Valid line
        }

        Map<String, String[]> accounts = profileEditor.loadAccounts();
        assertEquals(1, accounts.size()); // Should only load valid line
    }

    @Test
    public void testWriteAllAccountsEmptyMap() throws IOException {
        profileEditor.writeAllAccounts(new HashMap<>());

        try (BufferedReader br = new BufferedReader(new FileReader(testFile))) {
            assertNull(br.readLine());
        }
    }

    @Test(expected = IOException.class)
    public void testWriteAllAccountsToReadOnlyFile() throws IOException {
        testFile.setReadOnly();
        try {
            profileEditor.writeAllAccounts(Collections.singletonMap(
                    "test", new String[]{"pass", "email", "disabled"}));
        } finally {
            testFile.setWritable(true);
        }
    }

    @Test
    public void testUpdateUsernameNonExistentUser() throws IOException {
        assertFalse(profileEditor.updateUsername("nonexistent", "newuser"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdateEmailNonExistentUser() throws IOException {
        profileEditor.updateEmail("nonexistent", "new@email.com");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdatePasswordNonExistentUser() throws IOException {
        profileEditor.updatePassword("nonexistent", "NewPass123");
    }

    @Test
    public void testConsecutiveEmailAndPasswordUpdates() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(testFile))) {
            bw.write("testuser,oldpass,old@email.com,disabled");
        }

        profileEditor.updateEmail("testuser", "intermediate@email.com");
        profileEditor.updatePassword("testuser", "NewPass123");

        Map<String, String[]> accounts = profileEditor.loadAccounts();
        assertEquals("intermediate@email.com", accounts.get("testuser")[1]);
        assertNotEquals("oldpass", accounts.get("testuser")[0]);
    }
}