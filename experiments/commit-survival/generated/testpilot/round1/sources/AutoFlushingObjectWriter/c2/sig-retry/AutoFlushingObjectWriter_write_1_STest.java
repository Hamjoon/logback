package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AutoFlushingObjectWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.ObjectOutputStream;

/**
 * Tests for {@link AutoFlushingObjectWriter#write(Object)}.
 */
public class AutoFlushingObjectWriter_write_1_STest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: create a mock OutputStream to capture write/flush interactions
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        // ObjectOutputStream writes a stream header on construction, which we don't want to verify.
        ObjectOutputStream oos = new ObjectOutputStream(mockOut);
        // The constructor of AutoFlushingObjectWriter expects an ObjectOutputStream and a buffer size.
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(oos, 1024);
        // Reset the mock to discard the interactions caused by the stream header.
        Mockito.reset(mockOut);

        // Act: write a simple serializable object
        String payload = "test-message";
        writer.write(payload);

        // Assert: the underlying stream should have received a write call with a non‑empty byte array
        Mockito.verify(mockOut).write(Mockito.any(byte[].class), Mockito.eq(0), Mockito.anyInt());

        // Assert: the writer must flush the stream after each write
        Mockito.verify(mockOut).flush();
    }
}
