package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

/**
 * Tests the {@code toString()} implementation of {@link ResilientFileOutputStream}.
 */
public class ResilientFileOutputStream_toString_5_SBTest {

    @Test
    public void testToString() throws IOException {
        // Create a temporary file that will be used for the ResilientFileOutputStream.
        File tempFile = File.createTempFile("rfos-test", ".log");
        // Ensure the file is deleted on JVM exit (in case the test fails before explicit delete).
        tempFile.deleteOnExit();

        // Construct the ResilientFileOutputStream (append = false).
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false);
        try {
            // Compute the expected string using the same logic as the implementation.
            String expected = "c.q.l.c.recovery.ResilientFileOutputStream@" + System.identityHashCode(rfos);

            // Invoke the method under test.
            String actual = rfos.toString();

            // Verify that the actual string matches the expected format and value.
            assertEquals("ResilientFileOutputStream.toString() should return the class identifier plus identity hash code",
                         expected, actual);
        } finally {
            // Clean up resources.
            rfos.close();
            // Delete the temporary file.
            if (!tempFile.delete()) {
                // If deletion fails, schedule it for deletion on exit.
                tempFile.deleteOnExit();
            }
        }
    }
}
