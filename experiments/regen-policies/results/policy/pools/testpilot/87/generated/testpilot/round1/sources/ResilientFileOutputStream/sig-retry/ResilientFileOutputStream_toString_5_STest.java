package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;

/**
 * Tests for {@link ResilientFileOutputStream#toString()}.
 */
public class ResilientFileOutputStream_toString_5_STest {

    @Test
    public void testToString() throws Exception {
        // Create a temporary file that will be used by the ResilientFileOutputStream.
        File tempFile = File.createTempFile("rfos-test", ".log");
        tempFile.deleteOnExit();

        // Construct the ResilientFileOutputStream with the temporary file.
        // The constructor signature is (File file, boolean append, long bufferSize).
        // Using a buffer size of 0L (no buffering) for the test.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 0L);

        // Obtain the string representation.
        String description = rfos.toString();

        // Basic sanity checks.
        assertNotNull("toString() must not return null", description);
        // The description should contain the absolute path of the underlying file.
        assertThat("toString() should contain the file path",
                description, Matchers.containsString(tempFile.getAbsolutePath()));

        // Clean up.
        rfos.close();
    }
}
