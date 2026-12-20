package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ResilientFileOutputStream_toString_Test{

    /** Temporary file used for the tests */
    private static Path tempFilePath;

    /** Instance under test */
    private ResilientFileOutputStream resilientFileOutputStream;

    /**
     * Create a temporary file that will be shared by all test methods.
     * The file is created once because its creation is relatively expensive
     * and the {@code ResilientFileOutputStream} constructor expects a real
     * {@link java.io.File} object.
     */
    @BeforeAll
    static void setupBeforeAll() throws IOException {
        tempFilePath = Files.createTempFile("resilient-test-", ".log");
    }

    /**
     * Initialise a fresh {@link ResilientFileOutputStream} before each test.
     * The stream is opened in *append* mode with a modest buffer size.
     */
    @BeforeEach
    void setupBeforeEach() throws IOException {
        File file = tempFilePath.toFile();
        // buffer size of 1024 bytes is sufficient for the test and mirrors typical usage
        resilientFileOutputStream = new ResilientFileOutputStream(file, true, 1024L);
    }

    /**
     * Close the stream after each test to release the underlying file descriptor.
     */
    @AfterEach
    void teardownAfterEach() throws IOException {
        if (resilientFileOutputStream != null) {
            resilientFileOutputStream.close();
        }
    }

    /**
     * Delete the temporary file after all tests have finished.
     */
    @AfterAll
    static void teardownAfterAll() throws IOException {
        if (tempFilePath != null) {
            Files.deleteIfExists(tempFilePath);
        }
    }

    /**
     * Verify that {@code ResilientFileOutputStream#toString()} returns the
     * fully‑qualified class name followed by the identity hash code of the
     * instance, exactly as defined in the production code.
     */
    @Test
    void toString_returnsExpectedPattern() {
        // GIVEN – the instance is already created in @BeforeEach

        // WHEN
        String actual = resilientFileOutputStream.toString();

        // THEN
        String expected = "c.q.l.c.recovery.ResilientFileOutputStream@"
                + System.identityHashCode(resilientFileOutputStream);
        assertEquals(expected, actual,
                "toString() should return the class name and identity hash code");
    }
}