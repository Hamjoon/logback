package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

public class ResilientFileOutputStream_toString_5_SBTest {

    @Test
    public void testToString() throws IOException {
        // Arrange: create a temporary file and a ResilientFileOutputStream instance.
        // The constructor requires a File, an append flag and a buffer size (long).
        File tempFile = File.createTempFile("rfos-test", ".log");
        tempFile.deleteOnExit();

        // Use a small buffer size; the actual value does not affect toString().
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, true, 0L);

        // Act: obtain the string representation.
        String actual = rfos.toString();

        // Assert: the format must match the default Object.toString() implementation
        // i.e. fully‑qualified class name + '@' + hex representation of the identity hash code.
        String expected = rfos.getClass().getName() + "@" +
                Integer.toHexString(System.identityHashCode(rfos));

        assertEquals("ResilientFileOutputStream.toString() should return the expected format",
                expected, actual);
    }
}
