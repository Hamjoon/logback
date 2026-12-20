package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

/**
 * Tests the {@code toString()} implementation of {@link ResilientFileOutputStream}.
 */
public class ResilientFileOutputStream_toString_5_SBTest {

    @Test
    public void testToString() throws IOException {
        // Arrange: create a temporary file and a ResilientFileOutputStream instance.
        File tempFile = File.createTempFile("rfos-test", ".log");
        tempFile.deleteOnExit(); // ensure cleanup even if the test fails

        // The constructor now requires a third argument (buffer size). Use a sensible default.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 8192L);
        try {
            // Act: obtain the string representation.
            String actual = rfos.toString();

            // Assert: it must follow the exact format defined in the source.
            String expectedPrefix = "c.q.l.c.recovery.ResilientFileOutputStream@";
            int expectedHash = System.identityHashCode(rfos);
            String expected = expectedPrefix + expectedHash;

            assertEquals(
                "ResilientFileOutputStream.toString() should return the class identifier plus identity hash code",
                expected,
                actual
            );
        } finally {
            // Cleanup: close the stream and delete the temporary file.
            rfos.close();
            tempFile.delete();
        }
    }
}
