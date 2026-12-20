package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.channels.FileChannel;

import static org.junit.Assert.*;

public class ResilientFileOutputStream_getChannel_1_STest {

    @Test
    public void testGetChannel() throws IOException {
        // create a temporary file for the test
        File tempFile = File.createTempFile("rfos-test", ".log");
        tempFile.deleteOnExit();

        // the third argument is the buffer size (in bytes). 0 means “no buffering”.
        ResilientFileOutputStream rfos = null;
        try {
            // instantiate the ResilientFileOutputStream (non‑append mode)
            rfos = new ResilientFileOutputStream(tempFile, false, 0L);

            // the channel should be non‑null and open immediately after construction
            FileChannel channel = rfos.getChannel();
            assertNotNull("Channel must be non‑null after construction", channel);
            assertTrue("Channel must be open after construction", channel.isOpen());

            // close the stream and verify the channel is now closed (but still non‑null)
            rfos.close();
            FileChannel afterCloseChannel = rfos.getChannel();
            assertNotNull("Channel should still be returned after close", afterCloseChannel);
            assertFalse("Channel must be closed after the stream is closed", afterCloseChannel.isOpen());
        } finally {
            // ensure resources are released even if the test fails
            if (rfos != null) {
                rfos.close();
            }
        }
    }
}
