package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.channels.FileChannel;

/**
 * Tests for {@link ResilientFileOutputStream#getChannel()}.
 */
public class ResilientFileOutputStream_getChannel_1_STest {

    @Test
    public void testGetChannel() throws IOException {
        // Create a temporary file that will be used by the ResilientFileOutputStream
        File tempFile = File.createTempFile("rfos-test", ".log");
        // Ensure the file is removed after the JVM exits
        tempFile.deleteOnExit();

        // Construct the ResilientFileOutputStream (no append, no buffering, no safeWrite)
        // The constructor signature is (File file, boolean append, long bufferSize)
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 0L);
        try {
            // The channel should be non‑null and open while the stream is active
            FileChannel channel = rfos.getChannel();
            assertNotNull("Channel should be non‑null after opening the stream", channel);
            assertTrue("Channel should be open while the stream is active", channel.isOpen());
        } finally {
            // Close the stream to release resources
            rfos.close();
        }

        // After closing, getChannel() should return null (the underlying FileOutputStream is cleared)
        FileChannel afterClose = rfos.getChannel();
        assertNull("Channel should be null after the stream has been closed", afterClose);
    }
}
