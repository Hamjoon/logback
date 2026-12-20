package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

public class ResilientFileOutputStream_getDescription_3_STest {

    @Test
    public void testGetDescription() throws IOException {
        // Create a temporary file that will be used by the ResilientFileOutputStream
        File tempFile = File.createTempFile("rfos-test-", ".log");
        // Ensure the file is removed after the JVM exits
        tempFile.deleteOnExit();

        // The constructor now requires a third argument (a long, e.g., buffer size or timeout)
        // Use 0L as a neutral value that does not affect the behavior under test.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 0L);
        try {
            // Build the expected description string according to the implementation contract
            String expectedDescription = "ResilientFileOutputStream(" + tempFile.getAbsolutePath() + ")";
            // Verify that getDescription returns the expected value
            assertEquals("Description should match the expected format",
                         expectedDescription,
                         rfos.getDescription());
        } finally {
            // Clean up the stream to avoid resource leaks
            rfos.close();
        }
    }
}
