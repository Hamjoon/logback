package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;
import java.io.IOException;

/**
 * Test that {@link ResilientFileOutputStream#getFile()} returns the exact {@link File}
 * instance that was supplied to the constructor.
 *
 * The {@code ResilientFileOutputStream} constructor requires three arguments:
 * <ul>
 *   <li>the target {@code File}</li>
 *   <li>a {@code boolean} indicating whether to append to an existing file</li>
 *   <li>a {@code long} specifying the buffer size (0 means “no buffering”)</li>
 * </ul>
 * This test supplies {@code false} for “append” and {@code 0L} for the buffer size,
 * which are safe defaults for the purpose of the test.
 */
public class ResilientFileOutputStream_getFile_2_STest {

    @Test
    public void testGetFile() throws IOException {
        // Create a temporary file name (the file itself does not need to exist yet)
        File tempFile = File.createTempFile("rfosTest", ".log");
        // Delete it so that ResilientFileOutputStream will create it on its own
        assertTrue("Failed to delete temporary file before test", tempFile.delete());

        // The constructor now requires three arguments: file, append flag, and buffer size.
        // We use 'false' (do not append) and '0L' (no buffering) as sensible defaults.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 0L);
        try {
            // The getFile() method should return the exact File instance supplied at construction
            assertThat(rfos.getFile(), Matchers.equalTo(tempFile));
        } finally {
            // Clean up resources and the file created by the stream
            rfos.close();
            if (tempFile.exists()) {
                assertTrue("Failed to delete temporary file after test", tempFile.delete());
            }
        }
    }
}
