package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;

/**
 * Tests for {@link ObjectWriterFactory#newAutoFlushingObjectWriter(java.io.OutputStream)}.
 */
public class ObjectWriterFactory_newAutoFlushingObjectWriter_1_SDTest {

    @Test
    public void testNewAutoFlushingObjectWriter() throws IOException, ClassNotFoundException {
        // Arrange: a byte array stream to capture the writer's output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act: create the writer via the factory
        ObjectWriterFactory factory = new ObjectWriterFactory();
        // The factory returns an ObjectWriter (which also implements AutoFlushingObjectWriter)
        ObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Assert: writer is correctly instantiated
        assertNotNull("Factory should not return null", writer);
        assertThat("Returned writer should be an AutoFlushingObjectWriter",
                writer, Matchers.instanceOf(AutoFlushingObjectWriter.class));

        // Write a simple, serializable payload
        String payload = "test-message";
        writer.writeObject(payload);
        // No explicit flush – AutoFlushingObjectWriter should flush after each write

        // Verify that the payload can be read back from the captured bytes
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        Object read = ois.readObject();

        assertEquals("The object read back should match the one written", payload, read);
    }
}
