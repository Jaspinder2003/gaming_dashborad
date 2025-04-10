package authentication;

import org.junit.*;
import org.junit.rules.TemporaryFolder;

import java.io.*;
import java.util.*;

import static org.junit.Assert.*;

public class UserLogoutTest {
    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    private File sessionFile;

    @Before
    public void setUp() throws IOException {
        sessionFile = new File("session.csv");
        if (sessionFile.exists()) sessionFile.delete();
        sessionFile.createNewFile();
    }

    @After
    public void tearDown() {
        if (sessionFile.exists()) sessionFile.delete();
        System.setIn(System.in);
    }

    @Test
    public void testLogout_CancelledByUser() {
        String simulatedInput = "no\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        authentication.UserLogout.logout();

        assertTrue(sessionFile.exists());
    }

    @Test
    public void testLogout_NoActiveSessions() {
        String simulatedInput = "yes\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        authentication.UserLogout.logout();

        assertTrue(sessionFile.exists());
    }

    @Test
    public void testLogout_WrongUsername() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(sessionFile))) {
            writer.write("correctUser\n");
        }
        String simulatedInput = "yes\nwrongUser\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        authentication.UserLogout.logout();
        List<String> users = authentication.UserLogout.getSessionUsers();
        assertEquals(1, users.size());
        assertEquals("correctUser", users.get(0));
    }

    @Test
    public void testLogout_Success() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(sessionFile))) {
            writer.write("user1\n");
            writer.flush();
        }
        assertEquals(1, authentication.UserLogout.getSessionUsers().size());
        String simulatedInput = "yes\nuser1\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        try {
            authentication.UserLogout.logout();
        } catch (NoSuchElementException e) {
            System.out.println("Expected exception caught: " + e.getMessage());
        }
        assertTrue(authentication.UserLogout.getSessionUsers().isEmpty());
    }

    @Test
    public void testGetSessionUsers_EmptyFile() throws IOException {
        sessionFile.createNewFile();
        List<String> users = authentication.UserLogout.getSessionUsers();
        assertTrue(users.isEmpty());
    }

    @Test
    public void testGetSessionUsers_WithUsers() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(sessionFile))) {
            writer.write("user1\nuser2\n");
        }

        List<String> users = authentication.UserLogout.getSessionUsers();
        assertEquals(2, users.size());
        assertTrue(users.contains("user1"));
        assertTrue(users.contains("user2"));
    }

    @Test
    public void testClearSession_UserExists() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(sessionFile))) {
            writer.write("user1\nuser2\n");
        }

        authentication.UserLogout.clearSession("user1");

        List<String> users = authentication.UserLogout.getSessionUsers();
        assertEquals(1, users.size());
        assertEquals("user2", users.get(0));
    }

    @Test
    public void testClearSession_UserNotFound() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(sessionFile))) {
            writer.write("user1\n");
        }

        authentication.UserLogout.clearSession("user2");

        List<String> users = authentication.UserLogout.getSessionUsers();
        assertEquals(1, users.size());
        assertEquals("user1", users.get(0));
    }

    @Test
    public void testRedirectToLogin() {
        System.setIn(new ByteArrayInputStream("exit\n".getBytes()));
        authentication.UserLogout.redirectToLogin();

    }
    @Test
    public void testGetSessionUsers_IOException() {
        File file = new File("session.csv");
        file.setReadable(false);

        try {
            List<String> users = authentication.UserLogout.getSessionUsers();
            assertTrue(users.isEmpty());
        } finally {
            file.setReadable(true);
        }
    }
    @Test
    public void testClearSession_FileDoesNotExist() {
        File file = new File("session.csv");
        if (file.exists()) file.delete(); 

        authentication.UserLogout.clearSession("user1");

        assertFalse(file.exists());
    }
    @Test
    public void testGetSessionUsers_BlankLines() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("session.csv"))) {
            writer.write("\nuser1\n\nuser2\n");
        }

        List<String> users = authentication.UserLogout.getSessionUsers();
        assertEquals(2, users.size());
        assertTrue(users.contains("user1"));
        assertTrue(users.contains("user2"));
    }
    @Test
    public void testClearSession_IOException() throws IOException {
        File sessionFile = new File("session.csv");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(sessionFile))) {
            writer.write("user1\n");
        }

        sessionFile.setReadOnly();

        authentication.UserLogout.clearSession("user1");

        sessionFile.setWritable(true);

        List<String> users = authentication.UserLogout.getSessionUsers();
        assertEquals(1, users.size());
        assertEquals("user1", users.get(0));
    }
    @Test
    public void testGetSessionUsers_OnlyWhitespaceLines() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("session.csv"))) {
            writer.write("\n   \n\t\n");
        }

        List<String> users = authentication.UserLogout.getSessionUsers();
        assertTrue(users.isEmpty());
    }
    @Test
    public void testLogout_EmptyUsername() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("session.csv"))) {
            writer.write("user1\n");
        }

        String simulatedInput = "yes\n\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
        authentication.UserLogout.logout();

        List<String> users = authentication.UserLogout.getSessionUsers();
        assertEquals(1, users.size());
    }
    @Test
    public void testClearSession_SubstringMismatch() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("session.csv"))) {
            writer.write("user123\n");
        }

        authentication.UserLogout.clearSession("user");

        List<String> users = authentication.UserLogout.getSessionUsers();
        assertEquals(1, users.size());
        assertEquals("user123", users.get(0));
    }
    @Test
    public void testClearSession_FileWithBlankLines() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("session.csv"))) {
            writer.write("user1\n\n\n");
        }

        authentication.UserLogout.clearSession("user1");

        List<String> users = authentication.UserLogout.getSessionUsers();
        assertTrue(users.isEmpty());
    }
}
