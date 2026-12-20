package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.IOException;

/**
 * Tests {@link ObjectWriterFactory#newAutoFlushingObjectWriter(java.io.OutputStream)}.
 */
public class ObjectWriterFactory_newAutoFlushingObjectWriter_1_STest {

    @Test
    public void testNewAutoFlushingObjectWriter() throws IOException, ClassNotFoundException {
        // Arrange: a byte array output stream to capture the serialized data
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act: create the writer via the factory
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Assert: the writer instance is not null
        assertNotNull("Factory should return a non‑null writer", writer);

        // (Optional) verify that the concrete implementation class name contains the expected suffix.
        // The inner class is package‑private, so we cannot refer to it directly.
        assertTrue("Writer implementation should be AutoFlushingObjectWriter",
                writer.getClass().getSimpleName().contains("AutoFlushingObjectWriter"));

        // Use a simple, serializable payload
        String payload = "logback-test";

        // Write the object; the writer should flush automatically
        writer.writeObject(payload);

        // Verify that something was written to the underlying stream
        assertTrue("Underlying stream should contain data after write", baos.size() > 0);

        // Deserialize the data back and verify it matches the original payload
        try (ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(baos.toByteArray()))) {
            Object read = ois.readObject();
            assertEquals("Deserialized object should equal the original payload", payload, read);
        }
    }
}
