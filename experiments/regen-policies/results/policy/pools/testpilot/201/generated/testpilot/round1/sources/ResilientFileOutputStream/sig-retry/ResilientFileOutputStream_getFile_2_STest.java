package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class ResilientFileOutputStream_getFile_2_STest {

    @Test
    public void testGetFile() throws IOException {
        // Create a temporary file name (the file itself does not need to exist yet)
        File tempFile = File.createTempFile("rfos_test_", ".log");
        // Delete the file so that ResilientFileOutputStream will create it on first write
        assertTrue("Unable to delete temporary file", tempFile.delete());

        // The ResilientFileOutputStream constructor requires three arguments:
        //   1) the target file,
        //   2) a boolean indicating whether to append (false = overwrite),
        //   3) a buffer size (0L means “no buffering” – the default behaviour of the class).
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 0L);
        try {
            // Verify that getFile() returns a non‑null File instance
            File returnedFile = rfos.getFile();
            assertNotNull("getFile() returned null", returnedFile);

            // The returned File should represent the same pathname as the one we supplied
            assertEquals("Returned file does not match the original file",
                    tempFile.getAbsolutePath(),
                    returnedFile.getAbsolutePath());
        } finally {
            // Clean up resources and the temporary file
            rfos.close();
            if (tempFile.exists()) {
                assertTrue("Failed to delete temporary file during cleanup", tempFile.delete());
            }
        }
    }
}
