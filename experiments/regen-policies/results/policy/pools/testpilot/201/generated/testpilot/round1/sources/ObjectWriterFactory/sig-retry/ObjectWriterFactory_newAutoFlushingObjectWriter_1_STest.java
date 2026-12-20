package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;

/**
 * Tests for {@link ObjectWriterFactory#newAutoFlushingObjectWriter(OutputStream)}.
 */
public class ObjectWriterFactory_newAutoFlushingObjectWriter_1_STest {

    @Test
    public void testNewAutoFlushingObjectWriter() throws Exception {
        // Arrange: a byte array output stream to capture the serialized data
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act: create the writer via the factory
        ObjectWriterFactory factory = new ObjectWriterFactory();
        // The factory returns a standard ObjectOutputStream that flushes after each writeObject call.
        ObjectOutputStream writer = factory.newAutoFlushingObjectWriter(baos);

        // Write a simple, serializable object
        String original = "logback-test-message";
        writer.writeObject(original);
        // The factory‑provided writer should have flushed the stream automatically
        assertTrue("The underlying stream should be flushed after writeObject()", baos.size() > 0);

        // Verify that the serialized form can be deserialized back to the original object
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()));
        Object deserialized = ois.readObject();
        assertEquals("Deserialized object must equal the original", original, deserialized);
        ois.close();

        // Close the writer and ensure further writes are not allowed
        writer.close();
        try {
            writer.writeObject("should-fail");
            fail("Expected IOException when writing after the writer has been closed");
        } catch (IOException expected) {
            // Expected exception – the writer is closed
        }
    }
}
