package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Tests the {@code toString()} implementation of {@link ResilientFileOutputStream}.
 */
public class ResilientFileOutputStream_toString_5_SBTest {

    @Test
    public void testToString() throws Exception {
        // Create a temporary file for the stream (it will be deleted on exit)
        File tempFile = File.createTempFile("rfos-test", ".log");
        tempFile.deleteOnExit();

        // The ResilientFileOutputStream constructor requires a buffer size (the third argument).
        // A typical default buffer size is 8192 bytes.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 8192L);
        try {
            // Build the expected string using the same logic as the implementation.
            String expected = "c.q.l.c.recovery.ResilientFileOutputStream@" + System.identityHashCode(rfos);

            // Actual value from the method under test.
            String actual = rfos.toString();

            // Verify that the format and the hash code are exactly as expected.
            assertEquals("ResilientFileOutputStream.toString() did not return the expected value",
                         expected, actual);
        } finally {
            // Clean up the stream and the temporary file.
            rfos.close();
            tempFile.delete();
        }
    }
}
