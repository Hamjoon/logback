package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

/**
 * Tests the {@code toString()} implementation of {@link ResilientFileOutputStream}.
 *
 * The {@link ResilientFileOutputStream} constructor now requires a third argument
 * (the buffer size).  The test supplies a reasonable default (8192L) and then
 * verifies that the string representation contains the expected class name and
 * the absolute path of the underlying file.
 */
public class ResilientFileOutputStream_toString_5_SBTest {

    @Test
    public void testToString() throws IOException {
        // Create a temporary file that will be used for the ResilientFileOutputStream.
        File tempFile = File.createTempFile("rfos-test", ".log");
        // Ensure the file is deleted on JVM exit (in case the test fails before explicit delete).
        tempFile.deleteOnExit();

        // Construct the ResilientFileOutputStream (append = false, bufferSize = 8192 bytes).
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 8192L);
        try {
            // Invoke the method under test.
            String actual = rfos.toString();

            // Basic sanity checks – the string should contain the class name and the file path.
            assertNotNull("toString() must not return null", actual);
            assertTrue("toString() should contain the class name",
                       actual.contains("ResilientFileOutputStream"));
            assertTrue("toString() should contain the absolute path of the file",
                       actual.contains(tempFile.getAbsolutePath()));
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
