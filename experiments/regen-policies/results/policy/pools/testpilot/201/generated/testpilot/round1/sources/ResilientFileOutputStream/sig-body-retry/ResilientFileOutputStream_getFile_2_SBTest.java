package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

public class ResilientFileOutputStream_getFile_2_SBTest {

    @Test
    public void testGetFile() throws IOException {
        // Create a temporary file that will be used for the ResilientFileOutputStream
        File tempFile = File.createTempFile("rfos-test-", ".log");
        // Ensure the file is deleted when the JVM exits
        tempFile.deleteOnExit();

        // The constructor now requires a third argument (the buffer size in bytes).
        // Use a reasonable default, e.g., 8192 bytes (8 KiB), which is the typical default buffer size.
        long bufferSize = 8192L;

        // Instantiate the ResilientFileOutputStream (append = true is a common usage)
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, true, bufferSize);
        try {
            // Verify that getFile() returns the same File instance (or an equal one)
            File returnedFile = rfos.getFile();
            assertNotNull("getFile() should not return null", returnedFile);
            assertEquals(
                "The file returned by getFile() should be the same as the one supplied to the constructor",
                tempFile.getAbsolutePath(),
                returnedFile.getAbsolutePath()
            );
        } finally {
            // Clean up the stream to avoid resource leaks
            rfos.close();
        }
    }
}
