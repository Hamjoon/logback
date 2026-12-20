package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

public class ResilientFileOutputStream_getFile_2_STest {

    @Test
    public void testGetFile() throws IOException {
        // Create a temporary file that will be automatically deleted on JVM exit
        File tempFile = File.createTempFile("rfos_test", ".log");
        tempFile.deleteOnExit();

        // Construct the ResilientFileOutputStream with the temporary file (append = false)
        // and a size limit of 0 (meaning “no limit”). The third argument is required by the
        // current constructor signature: File, boolean, long.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 0L);

        // Verify that getFile() returns the same file instance (by absolute path)
        assertEquals(
                "The file returned by getFile() should match the one supplied to the constructor",
                tempFile.getAbsolutePath(),
                rfos.getFile().getAbsolutePath()
        );

        // Write some data to ensure the stream is functional
        rfos.write("sample".getBytes());

        // Close the stream and verify that getFile() still returns the original file
        rfos.close();
        assertEquals(
                "After closing, getFile() should still return the original file",
                tempFile.getAbsolutePath(),
                rfos.getFile().getAbsolutePath()
        );
    }
}
