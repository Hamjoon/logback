package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.security.Permission;
import java.util.Comparator;
import java.io.PrintStream;

class OnFileStatusListener_start_Test {

    private TestableOnFileStatusListener listener;

    // directory for temporary files created by the tests
    private Path tempDir;

    /**
     * Helper subclass that records calls to the protected logging methods.
     */
    static class TestableOnFileStatusListener extends OnFileStatusListener {

        final List<String> infoMessages = new ArrayList<>();

        final List<String> errorMessages = new ArrayList<>();

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable t) {
            errorMessages.add(msg);
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        listener = new TestableOnFileStatusListener();
        tempDir = Files.createTempDirectory("OnFileStatusListenerTest");
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Delete everything that was created under the temporary directory.
        Files.walk(tempDir).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        // Also delete the default file if it was created.
        Files.deleteIfExists(Paths.get("status.txt"));
        // Reset any custom SecurityManager that a test may have installed.
        System.setSecurityManager(null);
    }

    @Test
    void start_whenFilenameIsNull_usesDefaultAndAddsInfo() {
        // Given: filename is not set (null)
        listener.setFilename(null);
        // When
        listener.start();
        // Then
        assertEquals("status.txt", listener.getFilename(), "The default filename should be used when none is supplied.");
        assertTrue(listener.infoMessages.stream().anyMatch(msg -> msg.contains("File option not set. Defaulting to \"status.txt\"")), "An informational message about the default filename should be logged.");
        // The file should have been created in the working directory.
        File defaultFile = new File("status.txt");
        assertTrue(defaultFile.exists(), "The default status file should exist after start().");
    }

    @Test
    void start_whenFilenameIsProvided_usesGivenFileAndDoesNotLogInfo() throws IOException {
        // Given: a temporary file path is supplied
        Path customFile = Files.createTempFile(tempDir, "customStatus", ".log");
        listener.setFilename(customFile.toString());
        // When
        listener.start();
        // Then
        assertEquals(customFile.toString(), listener.getFilename(), "The listener should retain the filename that was supplied.");
        assertTrue(listener.infoMessages.isEmpty(), "No informational message should be logged when a filename is supplied.");
        // The file should exist (FileOutputStream with append=true creates it if missing)
        assertTrue(Files.exists(customFile), "The supplied status file should exist after start().");
    }

    @Test
    void start_whenFileCannotBeOpened_addsErrorAndDoesNotCreatePrintStream() throws IOException {
        // Given: a path that points to a directory (opening a FileOutputStream on a directory fails)
        Path dirPath = Files.createTempDirectory(tempDir, "notAFile");
        listener.setFilename(dirPath.toString());
        // When
        listener.start();
        // Then
        assertFalse(listener.errorMessages.isEmpty(), "An error message should be recorded when the file cannot be opened.");
        assertTrue(listener.errorMessages.stream().anyMatch(msg -> msg.contains("Failed to open [" + dirPath.toString() + "]")), "The error message should contain the problematic filename.");
        // No PrintStream should have been created; the absence of a STARTED status
        // (which would be added by super.start()) is sufficient evidence.
        assertNull(listener.getPrintStream(), "PrintStream must be null when opening the file fails.");
    }

    @Test
    void start_whenFilenameIsEmpty_addsErrorAndLeavesPrintStreamNull() {
        // Empty string is not treated as null – FileOutputStream throws FileNotFoundException.
        listener.setFilename("");
        listener.start();
        assertFalse(listener.errorMessages.isEmpty(), "An error message should be recorded for an empty filename.");
        assertTrue(listener.errorMessages.stream().anyMatch(msg -> msg.contains("Failed to open []")), "The error message should contain the empty filename.");
        assertNull(listener.getPrintStream(), "PrintStream must be null when opening an empty filename fails.");
    }

    @Test
    void start_whenFilenamePointsToExistingDirectory_addsErrorAndLeavesPrintStreamNull() throws IOException {
        // Create a real directory and use its path as the filename.
        Path existingDir = Files.createTempDirectory(tempDir, "existingDir");
        listener.setFilename(existingDir.toString());
        listener.start();
        assertFalse(listener.errorMessages.isEmpty(), "An error message should be recorded when the filename resolves to a directory.");
        assertTrue(listener.errorMessages.stream().anyMatch(msg -> msg.contains("Failed to open [" + existingDir.toString() + "]")), "The error message should contain the directory path.");
        assertNull(listener.getPrintStream(), "PrintStream must be null when the filename is a directory.");
    }

    @Test
    void start_multipleInvocations_reinitialisesPrintStreamWithoutException() throws IOException {
        Path file = Files.createTempFile(tempDir, "multiStart", ".log");
        listener.setFilename(file.toString());
        // First call – should succeed.
        listener.start();
        PrintStream firstPs = listener.getPrintStream();
        assertNotNull(firstPs, "First start() must create a PrintStream.");
        // Second call – must not throw and must create a (potentially new) PrintStream.
        assertDoesNotThrow(() -> listener.start(), "Second start() should not throw.");
        PrintStream secondPs = listener.getPrintStream();
        assertNotNull(secondPs, "Second start() must also result in a non‑null PrintStream.");
        // The two PrintStream instances may be distinct (new FileOutputStream) – we only assert they are not null.
        assertTrue(Files.exists(file), "The file must still exist after multiple start() calls.");
    }

    @Test
    void start_withRelativePathContainingParentNavigation_resolvesAndCreatesFile() throws IOException {
        // Create a subdirectory "target" inside the temporary directory.
        Path targetDir = Files.createDirectories(tempDir.resolve("target"));
        // Build a relative path that navigates up then down into the same directory.
        String relativePath = tempDir.resolve("target/../target/relative.log").toString();
        listener.setFilename(relativePath);
        listener.start();
        assertNotNull(listener.getPrintStream(), "PrintStream must be non‑null for a valid relative path.");
        Path expectedFile = targetDir.resolve("relative.log");
        assertTrue(Files.exists(expectedFile), "File resolved from relative path should exist.");
    }

    @Test
    void start_withUnicodeCharactersInFilename_createsFileSuccessfully() throws IOException {
        // Use a filename that contains Cyrillic characters.
        String unicodeFilename = tempDir.resolve("тест.log").toString();
        listener.setFilename(unicodeFilename);
        listener.start();
        assertNotNull(listener.getPrintStream(), "PrintStream must be non‑null for Unicode filename.");
        assertTrue(Files.exists(Paths.get(unicodeFilename)), "File with Unicode characters in its name should be created.");
    }

    @Test
    void start_whenSecurityManagerDeniesWrite_throwsSecurityException() {
        // Install a SecurityManager that denies write access to the specific directory.
        SecurityManager denyingSM = new SecurityManager() {

            @Override
            public void checkWrite(String file) {
                if (file != null && file.contains("protected")) {
                    throw new SecurityException("Write access denied to " + file);
                }
            }

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything else.
            }
        };
        System.setSecurityManager(denyingSM);
        // Use a path that the SecurityManager will reject.
        Path protectedPath = tempDir.resolve("protected/status.txt");
        listener.setFilename(protectedPath.toString());
        SecurityException thrown = assertThrows(SecurityException.class, listener::start, "start() should propagate SecurityException from the constructor of FileOutputStream.");
        assertTrue(thrown.getMessage().contains("Write access denied"), "The thrown SecurityException must contain the custom message.");
        // Because the exception propagates, no INFO or ERROR messages are recorded by our overrides.
        assertTrue(listener.infoMessages.isEmpty(), "No info messages should be logged when a SecurityException aborts start().");
        assertTrue(listener.errorMessages.isEmpty(), "No error messages should be logged when a SecurityException aborts start().");
        assertNull(listener.getPrintStream(), "PrintStream must remain null after a SecurityException.");
    }

    @ParameterizedTest(name = "[{index}] filename=\"{0}\" expectsInfo={1}")
    @CsvSource({ // filename, expectsInfoMessage
    // empty string -> error, not info
    // literal "null" string – treated as a normal name (no info)
    "'', false", // explicit valid name – no info
    "'null', true", "'status.txt', false" })
    void start_parameterisedFilenameHandling(String filename, boolean expectsInfo) throws IOException {
        // Map the literal "null" to a real null reference for the test.
        if ("null".equals(filename)) {
            listener.setFilename(null);
        } else {
            listener.setFilename(filename);
        }
        listener.start();
        if (expectsInfo) {
            assertFalse(listener.infoMessages.isEmpty(), "An informational message should be logged for the given input.");
        } else {
            assertTrue(listener.infoMessages.isEmpty(), "No informational message should be logged for the given input.");
        }
    }
}
