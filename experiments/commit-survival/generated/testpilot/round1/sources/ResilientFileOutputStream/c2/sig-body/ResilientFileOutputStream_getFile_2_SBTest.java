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
            // The constructor that takes only a File is available in Logback 1.x.
            // If the library version requires the (File, boolean) signature, the
            // boolean 'append' flag can be set to false.
            try {
                rfos = new ResilientFileOutputStream(tempFile);
            } catch (NoSuchMethodError | IllegalArgumentException e) {
                // Fallback to the (File, boolean) constructor
                rfos = new ResilientFileOutputStream(tempFile, false);
            }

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
                }
            }
        }
    }
}
