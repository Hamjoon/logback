package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

public class ResilientFileOutputStream_toString_5_SBTest {

    @Test
    public void testToString() throws IOException {
        // Arrange: create a temporary file and a ResilientFileOutputStream instance
        File tempFile = File.createTempFile("rfos-test", ".log");
        tempFile.deleteOnExit();

        // The constructor of ResilientFileOutputStream expects a File and an append flag.
        // Using 'true' for append does not affect the toString() implementation.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, true);

        // Act: obtain the string representation
        String actual = rfos.toString();

        // Assert: the format must match the hard‑coded prefix plus the identity hash code
        String expected = "c.q.l.c.recovery.ResilientFileOutputStream@" + System.identityHashCode(rfos);
        assertEquals("ResilientFileOutputStream.toString() should return the expected format",
                     expected, actual);
    }
}
