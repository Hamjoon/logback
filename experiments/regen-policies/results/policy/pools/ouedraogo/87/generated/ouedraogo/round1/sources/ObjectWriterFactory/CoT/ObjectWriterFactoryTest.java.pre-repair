package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.net.AutoFlushingObjectWriter;
import ch.qos.logback.core.net.ObjectWriterFactory;
import ch.qos.logback.core.net.ObjectWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.ByteArrayInputStream;

/**
 * JUnit 4 tests for {@link ObjectWriterFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal creation of an {@link AutoFlushingObjectWriter}.</li>
 *   <li>Behaviour when a {@code null} {@link OutputStream} is supplied.</li>
 *   <li>Propagation of {@link IOException} that may occur while constructing the underlying {@link ObjectOutputStream}.</li>
 * </ul>
 */
public class ObjectWriterFactoryTest {

    /**
     * Verify that a valid {@link OutputStream} results in a non‑null,
     * correctly typed {@link AutoFlushingObjectWriter} and that the writer can
     * successfully serialize an object.
     */
    @Test
    public void testNewAutoFlushingObjectWriterCreatesWriter() throws IOException, ClassNotFoundException {
        // Arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();

        // Act
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Assert – basic contract
        assertNotNull("Factory should not return null", writer);
        assertTrue("Returned instance must implement ObjectWriter", writer instanceof ObjectWriter);

        // Use the writer to write a test object and read it back to ensure proper serialization.
        String payload = "test-string";
        writer.write(payload); // Auto‑flushing writer flushes after each write.

        // Verify that something was written to the underlying stream.
        assertTrue("Underlying stream should contain data after write", baos.size() > 0);

        // Deserialize the object and verify its content.
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            Object read = ois.readObject();
            assertEquals("Deserialized object must match the original payload", payload, read);
        }
    }

    /**
     * Passing {@code null} as the {@link OutputStream} must result in a
     * {@link NullPointerException}. The {@link ObjectWriterFactory} does not
     * catch this exception, so it propagates to the caller.
     */
    @Test(expected = NullPointerException.class)
    public void testNewAutoFlushingObjectWriterWithNullThrowsNPE() throws IOException {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        factory.newAutoFlushingObjectWriter(null);
    }

    /**
     * Simulate an {@link IOException} occurring while the {@link ObjectOutputStream}
     * writes its header. The factory method should propagate the exception.
     */
    @Test(expected = IOException.class)
    public void testNewAutoFlushingObjectWriterIOExceptionPropagation() throws IOException {
        // An OutputStream that throws IOException on any write operation.
        class ThrowingOutputStream extends OutputStream {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced failure while writing stream header");
            }
        }

        ObjectWriterFactory factory = new ObjectWriterFactory();
        factory.newAutoFlushingObjectWriter(new ThrowingOutputStream());
    }

    /**
     * Verify that the reset frequency used by the created {@link AutoFlushingObjectWriter}
     * matches the constant defined in {@link CoreConstants}.
     *
     * This test uses reflection because the field is private.
     */
    @Test
    public void testResetFrequencyIsCoreConstant() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Access the private field 'resetFrequency' via reflection.
        java.lang.reflect.Field field = AutoFlushingObjectWriter.class.getDeclaredField("resetFrequency");
        field.setAccessible(true);
        int actualResetFreq = (int) field.get(writer);

        assertEquals("Reset frequency should be CoreConstants.OOS_RESET_FREQUENCY",
                CoreConstants.OOS_RESET_FREQUENCY, actualResetFreq);
    }
}
