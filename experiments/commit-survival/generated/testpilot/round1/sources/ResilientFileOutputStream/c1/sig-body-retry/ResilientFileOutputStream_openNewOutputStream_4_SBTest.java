package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class ResilientFileOutputStream_openNewOutputStream_4_SBTest {

    @Test
    public void testOpenNewOutputStream() throws Exception {
        // Create a temporary file and write initial content
        Path tempPath = Files.createTempFile("resilient-test-", ".log");
        File tempFile = tempPath.toFile();
        try {
            // write initial data
            Files.write(tempPath, "first".getBytes());

            // Instantiate the class under test.
            // The current ResilientFileOutputStream constructor requires:
            //   (File file, boolean append, long bufferSize)
            // We want to append to the existing file, so we pass `true`.
            // A typical buffer size is 8192 bytes.
            ResilientFileOutputStream resilient = new ResilientFileOutputStream(tempFile, true, 8192L);

            // Invoke the method under test
            OutputStream os = resilient.openNewOutputStream();

            // Verify that the returned stream is a BufferedOutputStream
            assertThat(os, instanceOf(BufferedOutputStream.class));

            // Write additional data and close the stream
            os.write("second".getBytes());
            os.close();

            // Verify that the file now contains the concatenated data (append mode)
            String content = new String(Files.readAllBytes(tempPath), "UTF-8");
            assertEquals("firstsecond", content);
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempPath);
        }
    }
}
