package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.net.AutoFlushingObjectWriter;
import ch.qos.logback.core.net.ObjectWriterFactory;
import ch.qos.logback.core.net.ObjectWriter;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class ObjectWriterFactoryTest {

    /**
     * Verify that the factory creates a non‑null AutoFlushingObjectWriter that
     * implements the ObjectWriter interface.
     */
    @Test
    public void testNewAutoFlushingObjectWriterCreatesWriter() throws IOException {
        // Arrange
        ObjectWriterFactory factory = new ObjectWriterFactory();
        OutputStream baos = new ByteArrayOutputStream();

        // Act
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Assert
        assertNotNull("Factory should not return null", writer);
        assertTrue("Returned instance must implement ObjectWriter",
                writer instanceof ObjectWriter);
        // The reset frequency constant is used in the constructor – we can at least
        // verify that the constant is a positive int (sanity check).
        assertTrue("OOS_RESET_FREQUENCY should be positive",
                CoreConstants.OOS_RESET_FREQUENCY > 0);
    }

    /**
     * Verify that a written object can be read back from the underlying stream.
     * The test writes a simple {@link String} and a {@code null} value, then reads
     * them back with an {@link ObjectInputStream} to ensure the writer really
     * forwards data to the supplied {@link OutputStream}.
     */
    @Test
    public void testWriteObjectAndReadBack() throws IOException, ClassNotFoundException {
        // Arrange
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        String payload = "Logback Test Message";

        // Act
        writer.write(payload);   // write a normal object
        writer.write(null);      // write a null reference

        // The AutoFlushingObjectWriter flushes on each write, so the data is
        // already available in the ByteArrayOutputStream.
        byte[] serialized = baos.toByteArray();

        // Read back the objects
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(serialized))) {
            Object read1 = ois.readObject();
            Object read2 = ois.readObject();

            // Assert
            assertEquals("The read object should be equal to the written string", payload, read1);
            assertNull("The second read object should be null (null was written)", read2);
        }
    }

    /**
     * Verify that passing a {@code null} {@link OutputStream} results in a
     * {@link NullPointerException}. The method signature declares {@code IOException},
     * but the underlying {@link java.io.ObjectOutputStream} constructor throws
     * {@code NullPointerException} when the stream argument is {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void testNullOutputStreamThrowsException() throws IOException {
        // Arrange
        ObjectWriterFactory factory = new ObjectWriterFactory();

        // Act
        factory.newAutoFlushingObjectWriter(null);

        // Exception is expected – no further assertions.
    }

    /**
     * Verify that multiple successive writes do not corrupt the stream.
     * This test writes several different serializable objects and then reads them
     * back in the same order.
     */
    @Test
    public void testMultipleWritesMaintainOrder() throws IOException, ClassNotFoundException {
        // Arrange
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        Integer intObj = 42;
        Double doubleObj = 3.14159;
        String stringObj = "order-test";

        // Act
        writer.write(intObj);
        writer.write(doubleObj);
        writer.write(stringObj);

        // Read back
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            Object readInt = ois.readObject();
            Object readDouble = ois.readObject();
            Object readString = ois.readObject();

            // Assert
            assertEquals(intObj, readInt);
            assertEquals(doubleObj, readDouble);
            assertEquals(stringObj, readString);
        }
    }
}
