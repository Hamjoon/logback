package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;

/**
 * Tests for {@link ResilientFileOutputStream#getFile()}.
 */
public class ResilientFileOutputStream_getFile_2_SBTest {

    @Test
    public void testGetFile() throws Exception {
        // Create a temporary file that will be used by the ResilientFileOutputStream.
        File tempFile = File.createTempFile("rfos_test_", ".log");
        // Ensure the file is removed after the JVM exits.
        tempFile.deleteOnExit();

        // Construct the ResilientFileOutputStream with the temporary file.
        // The constructor signature is (File, boolean, long) – the third argument
        // is the buffer size; using 0L lets the implementation decide the default.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 0L);
        try {
            // Verify that getFile() returns the exact File instance supplied to the constructor.
            assertThat(rfos.getFile(), Matchers.equalTo(tempFile));
        } finally {
            // Clean up the stream to avoid resource leaks.
            rfos.close();
        }
    }
}
