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
        // Create a temporary file that will be used by the ResilientFileOutputStream.
        File tempFile = File.createTempFile("rfos-test-", ".log");
        // Ensure the file is deleted on JVM exit (cleanup in case the test fails before close).
        tempFile.deleteOnExit();

        // Instantiate the ResilientFileOutputStream (append = false).
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false);
        try {
            // Obtain the description.
            String description = rfos.getDescription();

            // The description should contain the class name.
            assertThat(description, Matchers.startsWith("ResilientFileOutputStream"));

            // The description should contain the absolute path of the underlying file.
            assertThat(description, Matchers.containsString(tempFile.getAbsolutePath()));
        } finally {
            // Close the stream and delete the temporary file.
            rfos.close();
            tempFile.delete();
        }
    }
}
