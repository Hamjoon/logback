package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import java.io.File;
import java.io.IOException;
import java.nio.channels.FileChannel;
import static org.junit.Assert.*;

public class ResilientFileOutputStream_getChannel_1_SBTest {

    @Test
    public void testGetChannel() throws IOException {
        // 1. Create a temporary file for the ResilientFileOutputStream to write to.
        File tempFile = File.createTempFile("rfos-test", ".log");
        // Ensure the file is deleted on JVM exit (in case the test fails before explicit delete).
        tempFile.deleteOnExit();

        ResilientFileOutputStream rfos = null;
        try {
            // 2. Construct the ResilientFileOutputStream.
            // The constructor requires (File file, boolean append, long bufferSize).
            // We use 'false' for append and '0L' for bufferSize (default behaviour).
            rfos = new ResilientFileOutputStream(tempFile, false, 0L);

            // 3. Verify that getChannel() returns a non‑null, open FileChannel.
            FileChannel channel = rfos.getChannel();
            assertNotNull("Channel should be non‑null after construction", channel);
            assertTrue("Channel should be open after construction", channel.isOpen());

            // 4. Close the stream – the implementation sets the underlying FileOutputStream to null.
            rfos.close();

            // 5. After closing, getChannel() must return null.
            assertNull("Channel should be null after the stream is closed", rfos.getChannel());
        } finally {
            // 6. Clean up resources.
            if (rfos != null) {
                try {
                    rfos.close();
                } catch (Exception ignored) {
                }
            }
            // Delete the temporary file.
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }
    }
}
