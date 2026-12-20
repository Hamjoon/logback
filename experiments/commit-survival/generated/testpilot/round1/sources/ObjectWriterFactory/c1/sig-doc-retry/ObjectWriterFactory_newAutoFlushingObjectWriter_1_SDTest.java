package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ObjectWriterFactory;
import ch.qos.logback.core.net.AutoFlushingObjectWriter;
import ch.qos.logback.core.net.ObjectWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.OutputStream;

/**
 * Tests for {@link ObjectWriterFactory#newAutoFlushingObjectWriter(OutputStream)}.
 */
public class ObjectWriterFactory_newAutoFlushingObjectWriter_1_SDTest {

    @Test
    public void testNewAutoFlushingObjectWriter() throws Exception {
        // Create a real ByteArrayOutputStream to capture the bytes written.
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();

        // Mock an OutputStream and delegate its write/flush calls to the real stream.
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        Mockito.doAnswer(invocation -> {
            byte[] b = invocation.getArgument(0);
            int off = invocation.getArgument(1);
            int len = invocation.getArgument(2);
            realOut.write(b, off, len);
            return null;
        }).when(mockOut).write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        Mockito.doAnswer(invocation -> {
            int b = invocation.getArgument(0);
            realOut.write(b);
            return null;
        }).when(mockOut).write(Mockito.anyInt());

        Mockito.doAnswer(invocation -> {
            realOut.flush();
            return null;
        }).when(mockOut).flush();

        // Obtain the writer from the factory (factory method is non‑static).
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ObjectWriter writer = factory.newAutoFlushingObjectWriter(mockOut);
        assertNotNull("Factory should return a non‑null writer", writer);
        assertTrue("Writer should be an instance of AutoFlushingObjectWriter",
                writer instanceof AutoFlushingObjectWriter);

        // Write a simple, serializable object.
        String payload = "hello‑logback";
        writer.writeObject(payload);
        writer.close(); // also triggers a flush

        // Verify that the underlying stream was flushed at least once.
        Mockito.verify(mockOut, Mockito.atLeastOnce()).flush();

        // Ensure something was actually written.
        assertTrue("Underlying stream should contain data", realOut.size() > 0);

        // Deserialize the data to confirm the correct object was written.
        try (ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(realOut.toByteArray()))) {
            Object read = ois.readObject();
            assertEquals("Deserialized object should match the original", payload, read);
        }
    }
}
