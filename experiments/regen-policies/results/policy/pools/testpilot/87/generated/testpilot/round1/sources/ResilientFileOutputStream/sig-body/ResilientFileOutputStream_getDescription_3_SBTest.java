package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.assertEquals;

public class ResilientFileOutputStream_getDescription_3_SBTest {

    @Test
    public void testGetDescription() throws IOException {
        // Create a temporary file that will be automatically deleted on exit
        File tempFile = File.createTempFile("rfos-test-", ".log");
        tempFile.deleteOnExit();

        // Construct the ResilientFileOutputStream with the temporary file.
        // The constructor signature in Logback is:
        // ResilientFileOutputStream(File file, boolean append, boolean bufferedIO, int bufferSize)
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(
                tempFile,
                false,   // append
                false,   // bufferedIO
                0        // bufferSize
        );

        // Build the expected description string exactly as the implementation does.
        String expected = "file [" + tempFile + "]";

        // Verify that getDescription() returns the expected value.
        assertEquals(expected, rfos.getDescription());

        // Clean up the stream (close) to avoid resource leaks.
        rfos.close();
    }
}
