package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;

/**
 * Tests for {@link ResilientFileOutputStream#getChannel()}.
 */
public class ResilientFileOutputStream_getChannel_1_STest {

    @Test
    public void testGetChannel() throws Exception {
        // Arrange: create a temporary file and a ResilientFileOutputStream instance.
        File tempFile = File.createTempFile("resilient", ".log");
        tempFile.deleteOnExit();

        // The ResilientFileOutputStream constructor requires three arguments:
        //   (File file, boolean append, long bufferSize)
        // For the purpose of this test we do not need to append and we can use a
        // buffer size of 0 (no buffering) which is acceptable for the implementation.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 0L);
        try {
            // Act: obtain the channel.
            FileChannel channel = rfos.getChannel();

            // Assert: channel is non‑null and open.
            assertNotNull("Channel should not be null", channel);
            assertTrue("Channel should be open", channel.isOpen());

            // Write some data through the stream.
            byte[] data = "hello".getBytes("UTF-8");
            rfos.write(data);
            rfos.flush();

            // The channel's position should now equal the number of bytes written.
            assertEquals("Channel position should match bytes written", data.length, channel.position());

            // Read the data back via the channel to verify it is correctly written.
            channel.position(0);
            ByteBuffer buffer = ByteBuffer.allocate(data.length);
            int bytesRead = channel.read(buffer);
            assertEquals("Number of bytes read should match data length", data.length, bytesRead);
            buffer.flip();
            byte[] readBack = new byte[buffer.remaining()];
            buffer.get(readBack);
            assertArrayEquals("Data read back should equal data written", data, readBack);
        } finally {
            // Clean up resources.
            rfos.close();
            tempFile.delete();
        }
    }
}
