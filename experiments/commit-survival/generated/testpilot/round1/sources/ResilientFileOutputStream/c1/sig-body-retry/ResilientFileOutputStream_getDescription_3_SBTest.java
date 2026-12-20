package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

/**
 * Tests the {@link ResilientFileOutputStream#getDescription()} method.
 */
public class ResilientFileOutputStream_getDescription_3_SBTest {

    @Test
    public void testGetDescription() throws IOException {
        // Create a temporary file that will be used by the ResilientFileOutputStream.
        File tempFile = File.createTempFile("rfos-test-", ".log");
        // Ensure the file is removed after the JVM exits.
        tempFile.deleteOnExit();

        // The constructor used in Logback core is:
        // ResilientFileOutputStream(File file, boolean append, long bufferSize)
        // We use non‑appending mode and a buffer size of 0 (no buffering).
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(
                tempFile,
                false,   // append
                0L       // bufferSize (0 means no buffering)
        );

        try {
            // The description should be exactly "file [<absolute file path>]"
            String expected = "file [" + tempFile.getAbsolutePath() + "]";
            String actual = rfos.getDescription();

            assertEquals("The description returned by ResilientFileOutputStream is incorrect.",
                    expected, actual);
        } finally {
            // Clean up the stream to avoid resource leaks.
            rfos.close();
        }
    }
}
