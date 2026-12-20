package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ObjectWriterFactory;
import ch.qos.logback.core.net.ObjectWriter;
import ch.qos.logback.core.net.AutoFlushingObjectWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;

/**
 * Tests for {@link ObjectWriterFactory#newAutoFlushingObjectWriter(java.io.OutputStream)}.
 */
public class ObjectWriterFactory_newAutoFlushingObjectWriter_1_SDTest {

    @Test
    public void testNewAutoFlushingObjectWriter() throws Exception {
        // Arrange: a byte array output stream to capture the serialized data
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act: create the writer via the factory and write a test object
        ObjectWriterFactory factory = new ObjectWriterFactory();
        // Use the base type (ObjectWriter) which defines writeObject(...)
        ObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);
        assertNotNull("Factory should return a non‑null writer", writer);
        assertTrue("Returned writer should be an AutoFlushingObjectWriter",
                writer instanceof AutoFlushingObjectWriter);

        String payload = "logback-test-string";
        writer.writeObject(payload);
        // No explicit flush needed – AutoFlushingObjectWriter flushes after each write

        // Assert: data has been written to the underlying stream
        byte[] serialized = baos.toByteArray();
        assertTrue("Serialized output should not be empty after writeObject", serialized.length > 0);

        // Deserialize the data to verify the correct object was written
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(serialized))) {
            Object read = ois.readObject();
            assertEquals("Deserialized object should match the original payload", payload, read);
        }
    }
}
