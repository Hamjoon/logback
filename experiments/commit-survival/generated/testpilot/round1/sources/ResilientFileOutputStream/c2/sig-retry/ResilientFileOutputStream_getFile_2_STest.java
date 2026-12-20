package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link ResilientFileOutputStream#getFile()}.
 */
public class ResilientFileOutputStream_getFile_2_STest {

    @Test
    public void testGetFile() throws IOException {
        // Create a temporary file that will be used by the ResilientFileOutputStream.
        File tempFile = File.createTempFile("rfos_test_", ".log");
        tempFile.deleteOnExit();

        // Initialise the ResilientFileOutputStream with the temporary file.
        // The constructor requires: File, boolean (append), long (bufferSize).
        // We use 'false' for append and '0L' for the default buffer size.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 0L);
        try {
            // The getFile() method should return the exact File instance supplied at construction.
            assertThat(rfos.getFile(), Matchers.equalTo(tempFile));

            // Write a small payload to ensure the stream is functional.
            String payload = "JUnit test payload";
            rfos.write(payload.getBytes());
            rfos.flush();

            // The underlying file should now contain data.
            assertTrue("File should have been written to", tempFile.length() > 0);

            // After I/O operations, getFile() must still return the same File object.
            assertThat(rfos.getFile(), Matchers.sameInstance(tempFile));
        } finally {
            // Clean up resources.
            rfos.close();
            tempFile.delete();
        }
    }
}
