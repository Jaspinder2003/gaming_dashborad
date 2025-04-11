package authentication;

import org.junit.*;
import org.junit.rules.TemporaryFolder;

import java.io.*;
import java.util.*;

import static org.junit.Assert.*;

// Unit tests for UserLogout.
public class UserLogoutTest {

    // Creates a temporary folder for use in tests.
    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    private File sessionFile;

    @Before
    public void setUp() throws IOException {
        sessionFile = new File("session.csv"); // ensures sesion.csv exists and is empty.
        if (sessionFile.exists()) sessionFile.delete();
        sessionFile.createNewFile();
    }

    @After
    public void tearDown() { // removes session file.
        if (sessionFile.exists()) sessionFile.delete();
        System.setIn(System.in);
    }

    @Test // Test logout cancellation from user input.
    public void testLogout_CancelledByUser() {
        String simulatedInput = "no\n"; // Simulate user entering "no" when prompted for logout.
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        authentication.UserLogout.logout();

        assertTrue(sessionFile.exists()); // File should still exist since logout was canceled.

    @Test
    public void testLogout_NoActiveSessions() {
        String simulatedInput = "yes\n"; // Simulate user agreeing to logout.
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        authentication.UserLogout.logout();

        assertTrue(sessionFile.exists()); // File should still exist although it might be empty.
    }

    @Test
    public void testLogout_WrongUsername() throws IOException { // Attempt with wrong username.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(sessionFile))) {
            writer.write("correctUser\n"); // Add username to file.
        }
        String simulatedInput = "yes\nwrongUser\n"; // Simulate "yes" followed by an incorrect username
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        authentication.UserLogout.logout();
        List<String> users = authentication.UserLogout.getSessionUsers();
        assertEquals(1, users.size());
        assertEquals("correctUser", users.get(0)); // Original user should still be in the session file
    }

    @Test
    public void testLogout_Success() throws IOException { // Successful logout.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(sessionFile))) {
            writer.write("user1\n"); 
            writer.flush();
        }
        assertEquals(1, authentication.UserLogout.getSessionUsers().size());
        String simulatedInput = "yes\nuser1\n"; // Simulate correct logout input.
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        try {
            authentication.UserLogout.logout();
        } catch (NoSuchElementException e) {
            System.out.println("Expected exception caught: " + e.getMessage());
        }
        assertTrue(authentication.UserLogout.getSessionUsers().isEmpty()); // Ensures the user has been removed.
    }

    @Test
    public void testGetSessionUsers_EmptyFile() throws IOException { // Test getSessionUsers with empty session file.
        sessionFile.createNewFile();
        List<String> users = authentication.UserLogout.getSessionUsers();
        assertTrue(users.isEmpty());
    }

    @Test
    public void testGetSessionUsers_WithUsers() throws IOException { // Test getSessionUsers with valid entries.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(sessionFile))) {
            writer.write("user1\nuser2\n");
        }

        List<String> users = authentication.UserLogout.getSessionUsers();
        assertEquals(2, users.size());
        assertTrue(users.contains("user1"));
        assertTrue(users.contains("user2"));
    }

    @Test
    public void testClearSession_UserExists() throws IOException { // Test clearSession with an existing user.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(sessionFile))) {
            writer.write("user1\nuser2\n");
        }

        authentication.UserLogout.clearSession("user1");

        List<String> users = authentication.UserLogout.getSessionUsers();
        assertEquals(1, users.size());
        assertEquals("user2", users.get(0));
    }

    @Test
    public void testClearSession_UserNotFound() throws IOException { // Test clearSession with a non existing user.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(sessionFile))) {
            writer.write("user1\n");
        }

        authentication.UserLogout.clearSession("user2");

        List<String> users = authentication.UserLogout.getSessionUsers();
        assertEquals(1, users.size());
        assertEquals("user1", users.get(0));
    }

    @Test
    public void testRedirectToLogin() { // Test redirectToLogin with simulated input.
        System.setIn(new ByteArrayInputStream("exit\n".getBytes()));
        authentication.UserLogout.redirectToLogin();

    }
    @Test
    public void testGetSessionUsers_IOException() { // Test getSessionUsers handling IOException
        File file = new File("session.csv"); // Make file unreadable
        file.setReadable(false);

        try {
            List<String> users = authentication.UserLogout.getSessionUsers();
            assertTrue(users.isEmpty());
        } finally {
            file.setReadable(true); // Restore file
        }
    }
    @Test
    public void testClearSession_FileDoesNotExist() { // Test clearSession when file does not exist.
        File file = new File("session.csv");
        if (file.exists()) file.delete(); 

        authentication.UserLogout.clearSession("user1");

        assertFalse(file.exists()); // File should not be recreated
    }
    @Test
    public void testGetSessionUsers_BlankLines() throws IOException { // Ignoring blank lines.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("session.csv"))) {
            writer.write("\nuser1\n\nuser2\n");
        }

        List<String> users = authentication.UserLogout.getSessionUsers();
        assertEquals(2, users.size());
        assertTrue(users.contains("user1"));
        assertTrue(users.contains("user2"));
    }
    @Test
    public void testClearSession_IOException() throws IOException { // Handling IOException due to read-only file.
        File sessionFile = new File("session.csv");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(sessionFile))) {
            writer.write("user1\n");
        }

        sessionFile.setReadOnly(); // Make file read-only

        authentication.UserLogout.clearSession("user1");

        sessionFile.setWritable(true); // Restore

        List<String> users = authentication.UserLogout.getSessionUsers();
        assertEquals(1, users.size()); // User was not removed due to I/O error
        assertEquals("user1", users.get(0));
    }
    @Test
    public void testGetSessionUsers_OnlyWhitespaceLines() throws IOException { // Handling lines with only whitespace
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("session.csv"))) {
            writer.write("\n   \n\t\n"); // Only whitespace lines
        }

        List<String> users = authentication.UserLogout.getSessionUsers();
        assertTrue(users.isEmpty());
    }
    @Test
    public void testLogout_EmptyUsername() throws IOException { // Test logout with an empty username input.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("session.csv"))) {
            writer.write("user1\n");
        }

        String simulatedInput = "yes\n\n"; // User presses enter without typing a username
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        authentication.UserLogout.logout();

        List<String> users = authentication.UserLogout.getSessionUsers();
        assertEquals(1, users.size()); // User should remain
    }
    @Test
    public void testClearSession_SubstringMismatch() throws IOException { // Test clearSession does not remove similar usernames
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("session.csv"))) {
            writer.write("user123\n");
        }

        authentication.UserLogout.clearSession("user"); // Should not match "user123"

        List<String> users = authentication.UserLogout.getSessionUsers();
        assertEquals(1, users.size());
        assertEquals("user123", users.get(0));
    }
    @Test
    public void testClearSession_FileWithBlankLines() throws IOException { // Test clearSession handles file with extra blank lines.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("session.csv"))) {
            writer.write("user1\n\n\n");
        }

        authentication.UserLogout.clearSession("user1");

        List<String> users = authentication.UserLogout.getSessionUsers();
        assertTrue(users.isEmpty());
    }
}
