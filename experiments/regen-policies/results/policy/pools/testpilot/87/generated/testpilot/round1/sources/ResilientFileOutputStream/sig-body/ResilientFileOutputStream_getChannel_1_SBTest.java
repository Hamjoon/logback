package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.nio.channels.FileChannel;

public class ResilientFileOutputStream_getChannel_1_SBTest {

    @Test
    public void testGetChannel() throws Exception {
        // Create a temporary file for the test
        File tempFile = File.createTempFile("resilient", ".log");
        tempFile.deleteOnExit();

        // Construct the ResilientFileOutputStream (append = false)
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false);

        // When the stream is open, getChannel() must return a non‑null, open FileChannel
        FileChannel channel = rfos.getChannel();
        assertNotNull("Channel should be non‑null while the stream is open", channel);
        assertTrue("Channel should be open while the stream is open", channel.isOpen());

        // Close the stream – the implementation sets the internal OutputStream to null
        rfos.close();

        // After closing, getChannel() must return null
        assertNull("Channel should be null after the stream has been closed", rfos.getChannel());
    }
}
