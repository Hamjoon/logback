package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link ResilientFileOutputStream#getDescription()}.
 */
public class ResilientFileOutputStream_getDescription_3_STest {

    @Test
    public void testGetDescription() throws IOException {
        // create a temporary file that will be used by the ResilientFileOutputStream
        File tempFile = File.createTempFile("rfos-test", ".log");
        tempFile.deleteOnExit();

        // instantiate the class under test – the constructor signature in the current
        // Logback version is (File file, boolean append, long bufferSize)
        // we use a buffer size of 0 (no buffering) for the test.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(
                tempFile,
                false,   // append
                0L       // bufferSize
        );

        // obtain the description
        String description = rfos.getDescription();

        // basic sanity checks
        assertNotNull("Description must not be null", description);
        // the description should contain the absolute path of the underlying file
        assertThat("Description should contain the file path",
                description, Matchers.containsString(tempFile.getAbsolutePath()));
        // and it should start with the class name (as per Logback's implementation)
        assertThat("Description should start with the class name",
                description, Matchers.startsWith("ResilientFileOutputStream"));

        // clean up
        rfos.close();
    }
}
