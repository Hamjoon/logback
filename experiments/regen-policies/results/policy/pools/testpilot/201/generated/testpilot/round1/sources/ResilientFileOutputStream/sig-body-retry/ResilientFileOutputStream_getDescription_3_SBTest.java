package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.assertEquals;

public class ResilientFileOutputStream_getDescription_3_SBTest {

    @Test
    public void testGetDescription() throws Exception {
        // create a temporary file that will be used by the ResilientFileOutputStream
        File tempFile = File.createTempFile("rfos_test", ".log");
        tempFile.deleteOnExit();

        // instantiate the class under test.
        // ResilientFileOutputStream requires three arguments: the file, an append flag,
        // and a buffer size (in bytes). For the purpose of this test we use
        // append = false and bufferSize = 0 (no buffering).
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 0L);
        try {
            // invoke the method and verify the result
            String description = rfos.getDescription();
            assertEquals("file [" + tempFile + "]", description);
        } finally {
            // ensure the stream is closed to avoid resource leaks
            rfos.close();
        }
    }
}
