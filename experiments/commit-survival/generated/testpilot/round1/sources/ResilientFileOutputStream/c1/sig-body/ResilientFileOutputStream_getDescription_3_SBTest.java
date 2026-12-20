package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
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
        // ResilientFileOutputStream(File file, boolean append, boolean bufferedIO, int bufferSize)
        // We use non‑appending, non‑buffered mode for simplicity.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(
                tempFile,
                false,   // append
                false,   // bufferedIO
                0        // bufferSize (ignored when bufferedIO is false)
        );

        try {
            // The description should be exactly "file [<file path>]"
            String expected = "file [" + tempFile + "]";
            String actual = rfos.getDescription();

            assertEquals("The description returned by ResilientFileOutputStream is incorrect.",
                    expected, actual);
        } finally {
            // Clean up the stream to avoid resource leaks.
            rfos.close();
        }
    }
}
