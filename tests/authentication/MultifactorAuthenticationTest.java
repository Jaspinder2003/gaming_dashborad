package authentication;

import static org.junit.Assert.*;
import org.junit.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class MultifactorAuthenticationTest {
    private static final String CSV_FILE = "accounts.csv";
    private static final String BACKUP_FILE = "accounts_backup.csv";
    private PrintStream originalOut;
    private ByteArrayOutputStream outputCapture;

    @Before
    public void setUp() throws IOException {
        File prodFile = new File(CSV_FILE);
        if (prodFile.exists()) {
            File backupFile = new File(BACKUP_FILE);
            Files.copy(prodFile.toPath(), backupFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(CSV_FILE))) {
            bw.write("testuser,dummyPass,testuser@example.com");
            bw.newLine();
            bw.write("user2,password2,user2@example.com");
            bw.newLine();
        }
        originalOut = System.out;
        outputCapture = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputCapture));
    }

    @After
    public void tearDown() throws IOException {
        new File(CSV_FILE).delete();
        File backupFile = new File(BACKUP_FILE);
        if (backupFile.exists()) {
            Files.copy(backupFile.toPath(), new File(CSV_FILE).toPath(), StandardCopyOption.REPLACE_EXISTING);
            backupFile.delete();
        }
        System.setOut(originalOut);
    }

    private void resetOutputCapture() {
        outputCapture.reset();
    }

    private String waitForMFACode() throws Exception {
        long start = System.currentTimeMillis();
        while (System.currentTimeMillis() - start < 2000) {
            String out = outputCapture.toString();
            int index = out.indexOf("Your MFA code is:");
            if (index != -1) {
                int colon = out.indexOf(":", index);
                int end = out.indexOf("\n", colon);
                if (end == -1) {
                    end = out.length();
                }
                return out.substring(colon + 1, end).trim();
            }
            Thread.sleep(50);
        }
        return null;
    }

    private boolean runMFAProcessWithDynamicInput(String username, List<String> inputs) throws Exception {
        final PipedOutputStream pos = new PipedOutputStream();
        final PipedInputStream pis = new PipedInputStream(pos, 1024);
        final Scanner scanner = new Scanner(pis);
        final boolean[] resultHolder = new boolean[1];

        Thread mfaThread = new Thread(() -> {
            resultHolder[0] = MultifactorAuthentication.startMFAProcess(scanner, username);
        });
        mfaThread.start();

        Thread inputWriter = new Thread(() -> {
            try {
                for (String input : inputs) {
                    if ("CORRECT".equals(input)) {
                        String code = null;
                        long start = System.currentTimeMillis();
                        while (code == null && System.currentTimeMillis() - start < 2000) {
                            code = waitForMFACode();
                            Thread.sleep(50);
                        }
                        if (code != null) {
                            input = code;
                        }
                    }
                    pos.write((input + "\n").getBytes());
                    pos.flush();
                    Thread.sleep(100);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        inputWriter.start();

        mfaThread.join(3000);
        inputWriter.join(3000);
        scanner.close();
        pos.close();
        pis.close();
        return resultHolder[0];
    }

    private String captureMFACodeForUser(String username) throws Exception {
        resetOutputCapture();
        String dummyInput = "\n\n\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(dummyInput.getBytes()));
        MultifactorAuthentication.startMFAProcess(scanner, username);
        scanner.close();
        return waitForMFACode();
    }

    @Test
    public void testSuccessfulMFAProcess() throws Exception {
        boolean result = runMFAProcessWithDynamicInput("testuser", Arrays.asList("CORRECT"));
        assertTrue("MFA should succeed when the correct code is entered", result);
    }

    @Test
    public void testFailedMFAProcess() throws Exception {
        boolean result = runMFAProcessWithDynamicInput("testuser", Arrays.asList("wrong1", "wrong2", "wrong3"));
        assertFalse("MFA should fail after three incorrect attempts", result);
    }

    @Test
    public void testMFASuccessOnSecondAttempt() throws Exception {
        boolean result = runMFAProcessWithDynamicInput("testuser", Arrays.asList("wrong1", "CORRECT", ""));
        assertTrue("MFA should succeed on the second attempt when the correct code is entered", result);
    }

    @Test
    public void testMFAForNonexistentUser() throws Exception {
        boolean result = runMFAProcessWithDynamicInput("nonexistent", Arrays.asList("anycode", "", ""));
        assertFalse("MFA should fail for a nonexistent user", result);
    }

    @Test
    public void testMFAWithEmptyInput() throws Exception {
        boolean result = runMFAProcessWithDynamicInput("testuser", Arrays.asList("", "", ""));
        assertFalse("MFA should fail when empty inputs are provided", result);
    }

    @Test
    public void testDifferentCodeForDifferentUsers() throws Exception {
        String code1 = captureMFACodeForUser("testuser");
        resetOutputCapture();
        String code2 = captureMFACodeForUser("user2");
        if (code1 != null && code1.equals(code2)) {
            resetOutputCapture();
            code2 = captureMFACodeForUser("user2");
        }
        assertNotEquals("Different users should receive different MFA codes", code1, code2);
    }

    @Test
    public void testMFACodeFormat() throws Exception {
        java.lang.reflect.Method method = MultifactorAuthentication.class.getDeclaredMethod("generateOneTimeCode", int.class);
        method.setAccessible(true);
        String code = (String) method.invoke(null, 6);
        assertNotNull("Generated MFA code should not be null", code);
        assertTrue("MFA code should contain only digits", code.matches("\\d+"));
        assertEquals("MFA code should be 6 digits long", 6, code.length());
    }
}
