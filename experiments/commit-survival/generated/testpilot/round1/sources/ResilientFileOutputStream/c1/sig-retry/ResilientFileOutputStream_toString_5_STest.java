package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;

/**
 * Tests the {@link ResilientFileOutputStream#toString()} implementation.
 */
public class ResilientFileOutputStream_toString_5_STest {

    @Test
    public void testToString() throws Exception {
        // Create a temporary file that will be used by the ResilientFileOutputStream.
        File tempFile = File.createTempFile("rfos-test", ".log");
        tempFile.deleteOnExit();

        /*
         * The constructor available in the version of Logback used for this test
         * expects a {@code long} as the third argument (the buffer size).  The
         * original test passed a {@code boolean} which caused a compilation error.
         *
         * We create the stream with a buffer size of 0 (no buffering) and then
         * explicitly set the prudent flag to {@code false} to preserve the original
         * test semantics (append = false, prudent = false).
         */
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 0L);
        rfos.setPrudent(false);   // match the original “prudent = false” intention

        try {
            String description = rfos.toString();

            // The string representation must not be null.
            assertNotNull("toString() returned null", description);

            // It should contain the absolute path of the underlying file.
            assertThat("toString() should contain the file path",
                    description, Matchers.containsString(tempFile.getAbsolutePath()));
        } finally {
            // Ensure the stream is closed even if the assertion fails.
            rfos.close();
        }
    }
}
