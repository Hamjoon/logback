package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;
import java.nio.channels.FileChannel;
import java.io.IOException;

public class ResilientFileOutputStream_getChannel_1_SBTest {

    @Test
    public void testGetChannel() throws IOException {
        // Create a temporary file that will be automatically deleted on exit
        File tempFile = File.createTempFile("rfos-test", ".log");
        tempFile.deleteOnExit();

        // Initialise ResilientFileOutputStream (append = false, bufferSize = 0L)
        // The third argument is a long (buffer size) in the version of Logback used in this project.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 0L);

        // The channel should be non‑null and open while the stream is active
        FileChannel channelBeforeClose = rfos.getChannel();
        assertNotNull("Channel should be non‑null after construction", channelBeforeClose);
        assertTrue("Channel should be open while stream is open", channelBeforeClose.isOpen());

        // Close the stream – this should nullify the internal OutputStream (os)
        rfos.close();

        // After closing, getChannel() must return null
        FileChannel channelAfterClose = rfos.getChannel();
        assertThat("Channel should be null after the stream is closed", channelAfterClose, Matchers.nullValue());
    }
}
