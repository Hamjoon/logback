package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Tests for {@link ResilientFileOutputStream#getDescription()}.
 */
public class ResilientFileOutputStream_getDescription_3_SBTest {

    @Test
    public void testGetDescription() throws Exception {
        // Create a temporary file that will be used by the ResilientFileOutputStream.
        File tempFile = File.createTempFile("rfos-test", ".log");
        // Ensure the file is removed after the JVM exits (in case the test fails before cleanup).
        tempFile.deleteOnExit();

        // The third argument is the buffer size required by the constructor.
        // A value of 0 disables buffering, which is fine for this test.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, true, 0L);

        try {
            // Verify that the description matches the expected format.
            String expected = "file [" + tempFile.getAbsolutePath() + "]";
            String actual = rfos.getDescription();
            assertEquals("The description should contain the file path in the expected format.",
                         expected, actual);
        } finally {
            // Clean up the stream.
            rfos.close();
        }
    }
}
