package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;

/**
 * Tests the {@link ResilientFileOutputStream#toString()} implementation.
 * The {@code toString()} method is expected to contain the class name and the
 * absolute path of the underlying file.
 */
public class ResilientFileOutputStream_toString_5_STest {

    @Test
    public void testToString() throws IOException {
        // Arrange: create a temporary file and a resilient output stream for it
        File tempFile = File.createTempFile("rfos-test", ".log");
        tempFile.deleteOnExit(); // ensure cleanup after the test

        // The constructor now requires a third argument (buffer size). Use 0L for the default.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, true, 0L);

        try {
            // Act: obtain the string representation
            String description = rfos.toString();

            // Assert: the description is non‑null and contains expected information
            assertNotNull("toString() must not return null", description);
            assertThat("toString() should contain the class name",
                    description, Matchers.startsWith("ResilientFileOutputStream"));
            assertThat("toString() should contain the absolute file path",
                    description, Matchers.containsString(tempFile.getAbsolutePath()));
        } finally {
            // Cleanup: close the stream to release the file handle
            rfos.close();
        }
    }
}
