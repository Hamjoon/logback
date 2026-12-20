package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link ResilientFileOutputStream#getFile()}.
 */
public class ResilientFileOutputStream_getFile_2_SBTest {

    @Test
    public void testGetFile() throws IOException {
        // Arrange: create a temporary file that will be used by the stream
        File tempFile = File.createTempFile("rfos-test-", ".log");
        tempFile.deleteOnExit();

        // Act: construct the ResilientFileOutputStream and retrieve the file reference
        ResilientFileOutputStream rfos = null;
        try {
            // The current Logback constructor requires (File, boolean, long)
            // Use a buffer size of 0 (no buffering) for the test.
            rfos = new ResilientFileOutputStream(tempFile, false, 0L);

            File returnedFile = rfos.getFile();

            // Assert: the returned File should be the same instance (or at least equal) to the one supplied
            assertNotNull("getFile() must not return null", returnedFile);
            assertEquals("The file returned by getFile() should match the original file",
                    tempFile.getAbsolutePath(), returnedFile.getAbsolutePath());
        } finally {
            // Cleanup: close the stream if it was opened
            if (rfos != null) {
                try {
                    rfos.close();
                } catch (IOException ignored) {
                    // ignore
                }
            }
        }
    }
}
