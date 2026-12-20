package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.net.AutoFlushingObjectWriter;
import ch.qos.logback.core.net.ObjectWriterFactory;
import org.junit.Test;

import java.io.*;

import static org.junit.Assert.*;

public class ObjectWriterFactoryTest {

    /**
     * Verify that {@link ObjectWriterFactory#newAutoFlushingObjectWriter(OutputStream)}
     * returns a non‑null {@link AutoFlushingObjectWriter} and that the writer can
     * successfully serialize a simple object. The serialized bytes are read back
     * with an {@link ObjectInputStream} to confirm integrity.
     */
    @Test
    public void testWriterSerializesObject() throws Exception {
        // Arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();

        // Act
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);
        assertNotNull("Factory must not return null", writer);

        String payload = "test-string";
        writer.write(payload); // Auto‑flushing should have flushed the stream header + object

        // Assert – read the object back
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            Object read = ois.readObject();
            assertEquals("Deserialized object must equal the original payload", payload, read);
        }
    }

    /**
     * Write several objects in a row and read them back. This exercises the
     * reset‑frequency logic indirectly – the writer must be able to handle more
     * writes than {@link CoreConstants#OOS_RESET_FREQUENCY} without throwing.
     */
    @Test
    public void testWriterHandlesMultipleWrites() throws Exception {
        // Arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        int writeCount = CoreConstants.OOS_RESET_FREQUENCY + 3; // exceed the reset threshold
        for (int i = 0; i < writeCount; i++) {
            writer.write("msg-" + i);
        }

        // Assert – read all objects back in the same order
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            for (int i = 0; i < writeCount; i++) {
                Object obj = ois.readObject();
                assertEquals("msg-" + i, obj);
            }
            // No more objects should be present
            try {
                ois.readObject();
                fail("Expected EOFException after all objects have been read");
            } catch (EOFException expected) {
                // expected path
            }
        }
    }

    /**
     * The factory should fail fast when a {@code null} stream is supplied.
     * The underlying {@link ObjectOutputStream} constructor will throw a
     * {@link NullPointerException}, which we propagate.
     */
    @Test(expected = NullPointerException.class)
    public void testFactoryWithNullOutputStream() throws Exception {
        new ObjectWriterFactory().newAutoFlushingObjectWriter(null);
    }

    /**
     * Simulate an {@link OutputStream} that throws an {@link IOException}
     * during the write of the stream header. The factory must propagate this
     * exception.
     */
    @Test
    public void testFactoryPropagatesIOExceptionFromOutputStream() {
        // Arrange – a stream that fails on any write
        OutputStream failingStream = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("simulated write failure");
            }
        };

        // Act & Assert
        try {
            new ObjectWriterFactory().newAutoFlushingObjectWriter(failingStream);
            fail("Expected IOException to be thrown by the factory");
        } catch (IOException e) {
            assertEquals("simulated write failure", e.getMessage());
        }
    }
}
