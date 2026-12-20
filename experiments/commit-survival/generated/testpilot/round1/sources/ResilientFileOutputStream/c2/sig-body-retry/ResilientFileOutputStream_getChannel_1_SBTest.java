package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;

import java.io.File;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class ResilientFileOutputStream_getChannel_1_SBTest {

    @Test
    public void testGetChannel() throws Exception {
        // Create a temporary file for the test
        Path tempPath = Files.createTempFile("rfos-test", ".log");
        File tempFile = tempPath.toFile();

        // Instantiate the ResilientFileOutputStream (append = false, bufferSize = 0)
        // The third argument is the buffer size; using 0L disables buffering for the test.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 0L);

        // Before closing, getChannel() should return a non‑null FileChannel
        FileChannel channelBeforeClose = rfos.getChannel();
        assertNotNull("Channel should be non‑null before the stream is closed", channelBeforeClose);
        assertTrue("Channel should be open before close", channelBeforeClose.isOpen());

        // Close the stream – this should set the internal OutputStream to null
        rfos.close();

        // After closing, getChannel() must return null
        assertNull("Channel should be null after the stream is closed", rfos.getChannel());

        // Clean up the temporary file
        Files.deleteIfExists(tempPath);
    }
}
