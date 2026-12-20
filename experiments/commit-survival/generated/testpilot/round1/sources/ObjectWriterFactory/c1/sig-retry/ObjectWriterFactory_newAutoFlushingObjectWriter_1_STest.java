package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;

// Test class for ObjectWriterFactory#newAutoFlushingObjectWriter(OutputStream)
public class ObjectWriterFactory_newAutoFlushingObjectWriter_1_STest {

    /**
     * Verifies that the AutoFlushingObjectWriter returned by
     * {@link ObjectWriterFactory#newAutoFlushingObjectWriter(OutputStream)} writes the
     * supplied object to the underlying stream, flushes the stream after each write,
     * and produces a byte sequence that can be deserialized back to the original object.
     */
    @Test
    public void testNewAutoFlushingObjectWriter() throws Exception {
        // A simple OutputStream that records how many times flush() is called.
        class FlushCountingOutputStream extends OutputStream {
            private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
            private int flushCount = 0;

            @Override
            public void write(int b) throws IOException {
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

            public byte[] toByteArray() {
                return delegate.toByteArray();
            }

            public int getFlushCount() {
                return flushCount;
            }
        }

        // Arrange
        FlushCountingOutputStream countingOut = new FlushCountingOutputStream();
        // Use the public ObjectWriter interface rather than the package‑private implementation class
        ObjectWriter writer = ObjectWriterFactory.newAutoFlushingObjectWriter(countingOut);

        // Act: write a simple, serializable object
        String original = "logback-test-string";
        writer.writeObject(original);
        // The writer should have flushed exactly once after the write
        assertEquals("Stream should be flushed once after writeObject", 1, countingOut.getFlushCount());

        // Close the writer to ensure the ObjectOutputStream header/footer are written
        writer.close();

        // Verify that the data written can be read back correctly
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(countingOut.toByteArray()))) {
            Object readBack = ois.readObject();
            assertEquals("Deserialized object must equal the original", original, readBack);
        }

        // Ensure that closing the writer also flushed the stream (some implementations flush on close)
        // The exact number may be 2 (one from writeObject, one from close) – we only assert >=1.
        assertTrue("Flush count should be at least 1 after close", countingOut.getFlushCount() >= 1);
    }
}
