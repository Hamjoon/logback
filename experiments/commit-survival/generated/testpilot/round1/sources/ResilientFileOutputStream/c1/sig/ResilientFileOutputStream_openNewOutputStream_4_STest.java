package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.OutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Tests the {@link ResilientFileOutputStream#openNewOutputStream()} method.
 */
public class ResilientFileOutputStream_openNewOutputStream_4_STest {

    @Test
    public void testOpenNewOutputStream() throws IOException {
        // Create a temporary directory for the test files
        Path tempDir = Files.createTempDirectory("rfosTest");
        Path testFile = tempDir.resolve("test.log");

        // Ensure the file does not exist before we start
        assertFalse("Test file should not exist before the test", Files.exists(testFile));

        // Instantiate the ResilientFileOutputStream with the path of the test file
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(testFile.toString());

        OutputStream os = null;
        try {
            // Open a new output stream – this is the method under test
            os = rfos.openNewOutputStream();

            // Verify that a non‑null stream is returned
            assertNotNull("openNewOutputStream should return a non‑null OutputStream", os);

            // Write a known byte sequence to the stream
            byte[] data = "logback-test".getBytes("UTF-8");
            os.write(data);
            os.flush();

            // After writing, the file must exist
            assertTrue("File should be created after writing", Files.exists(testFile));

            // Verify the file content matches what we wrote
            byte[] readBack = Files.readAllBytes(testFile);
            assertArrayEquals("File content should match the written data", data, readBack);
        } finally {
            // Close the stream if it was opened
            if (os != null) {
                try {
                    os.close();
                } catch (IOException ignored) {
                }
            }
            // Clean up the temporary files and directory
            try {
                Files.deleteIfExists(testFile);
                Files.deleteIfExists(tempDir);
            } catch (IOException ignored) {
            }
        }
    }
}
