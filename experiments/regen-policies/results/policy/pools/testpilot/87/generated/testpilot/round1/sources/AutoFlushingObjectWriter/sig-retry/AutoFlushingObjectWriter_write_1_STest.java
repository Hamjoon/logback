package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AutoFlushingObjectWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;

/**
 * Tests for {@link AutoFlushingObjectWriter#write(Object)}.
 */
public class AutoFlushingObjectWriter_write_1_STest {

    /**
     * Verifies that {@code write(Object)} serialises the supplied object
     * correctly and flushes the underlying stream exactly once.
     */
    @Test
    public void testWrite() throws Exception {
        // Arrange: a recording output stream that captures written bytes and flush calls.
        RecordingOutputStream recordingOut = new RecordingOutputStream();

        // AutoFlushingObjectWriter writes objects to the supplied ObjectOutputStream.
        // The constructor expects an ObjectOutputStream and a buffer size (int).
        ObjectOutputStream oos = new ObjectOutputStream(recordingOut);
        // Use a buffer size of 0 to avoid any additional buffering logic.
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(oos, 0);

        String original = "logback-test";

        // Act: write the object.
        writer.write(original);
        // No explicit close() – the writer does not expose a close method.
        // The writer should have flushed the underlying stream after the write.

        // Assert: the underlying stream was flushed exactly once.
        assertEquals("flush should be called once after write", 1, recordingOut.getFlushCount());

        // Assert: the serialized form can be read back and equals the original object.
        ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(recordingOut.getBytes()));
        Object deserialized = ois.readObject();
        assertEquals("deserialized object should match the original", original, deserialized);
    }

    /**
     * Simple OutputStream that records the number of times {@code flush()} is called
     * and stores all written bytes in a backing {@link ByteArrayOutputStream}.
     */
    private static class RecordingOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private int flushCount = 0;

        @Override
        public void write(int b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            delegate.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            flushCount++;
            delegate.flush();
        }

        @Override
        public void close() throws IOException {
            delegate.close();
        }

        int getFlushCount() {
            return flushCount;
        }

        byte[] getBytes() {
            return delegate.toByteArray();
        }
    }
}
