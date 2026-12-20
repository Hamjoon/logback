package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Path;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.regex.Pattern;

@ExtendWith(MockitoExtension.class)
class ResilientFileOutputStream_toString_Test {

    /**
     * Temporary directory supplied by JUnit 5.
     */
    @TempDir
    static Path tempDir;

    /**
     * Instance under test.
     */
    private ResilientFileOutputStream resilientFileOutputStream;

    /**
     * The file used to construct the stream.
     */
    private File testFile;

    @BeforeEach
    void setupBeforeEach() throws FileNotFoundException {
        // Create a temporary file inside the @TempDir directory.
        testFile = tempDir.resolve("test.log").toFile();
        // The constructor parameters: (File, boolean append, long bufferSize)
        // Use a small buffer size for speed; append = false.
        resilientFileOutputStream = new ResilientFileOutputStream(testFile, false, 1024L);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the primary stream to release the underlying file handle.
        if (resilientFileOutputStream != null) {
            resilientFileOutputStream.close();
        }
        // The temporary file will be removed automatically by JUnit's @TempDir.
    }

    @Test
    void toString_returnsCorrectPrefixAndIdentityHashCode() {
        // GIVEN
        String actual = resilientFileOutputStream.toString();
        // THEN
        String expectedPrefix = "c.q.l.c.recovery.ResilientFileOutputStream@";
        assertTrue(actual.startsWith(expectedPrefix), "toString() should start with the expected prefix");
        // Extract the hash‑code part after the '@' character.
        String hashPart = actual.substring(actual.indexOf('@') + 1);
        int actualHash = Integer.parseInt(hashPart);
        int expectedHash = System.identityHashCode(resilientFileOutputStream);
        assertEquals(expectedHash, actualHash, "The hash code part of toString() must match System.identityHashCode(this)");
    }

    /**
     * Ensure that consecutive invocations on the same instance return an identical string.
     */
    @Test
    void toString_returnsSameValueOnConsecutiveCalls() {
        // WHEN
        String firstCall = resilientFileOutputStream.toString();
        String secondCall = resilientFileOutputStream.toString();
        // THEN
        assertEquals(firstCall, secondCall, "Multiple calls to toString() on the same instance must return the same value");
    }

    /**
     * Two distinct {@link ResilientFileOutputStream} objects must produce strings with
     * different identity hash codes (i.e., different numeric suffixes).
     */
    @Test
    void toString_differentInstancesProduceDifferentHashCodes() throws IOException {
        // GIVEN: a second instance backed by a different temporary file
        File secondFile = tempDir.resolve("test2.log").toFile();
        ResilientFileOutputStream secondStream = new ResilientFileOutputStream(secondFile, false, 1024L);
        try {
            // WHEN
            String firstString = resilientFileOutputStream.toString();
            String secondString = secondStream.toString();
            // Extract numeric parts
            int firstHash = Integer.parseInt(firstString.substring(firstString.indexOf('@') + 1));
            int secondHash = Integer.parseInt(secondString.substring(secondString.indexOf('@') + 1));
            // THEN
            assertNotEquals(firstHash, secondHash, "Different instances should have different identity hash codes");
        } finally {
            // Ensure the second stream is closed even if the assertion fails
            secondStream.close();
        }
    }

    /**
     * Validate the exact format of the returned string using a regular expression.
     * The expected pattern is {@code ^c\.q\.l\.c\.recovery\.ResilientFileOutputStream@\d+$}.
     */
    @Test
    void toString_matchesExpectedRegex() {
        // WHEN
        String actual = resilientFileOutputStream.toString();
        // THEN
        Pattern pattern = Pattern.compile("^c\\.q\\.l\\.c\\.recovery\\.ResilientFileOutputStream@\\d+$");
        assertTrue(pattern.matcher(actual).matches(), "toString() must match the exact format: " + pattern.pattern());
    }
}
