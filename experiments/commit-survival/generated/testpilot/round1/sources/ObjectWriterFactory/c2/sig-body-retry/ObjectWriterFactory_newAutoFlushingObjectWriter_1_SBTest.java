package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ObjectWriterFactory_newAutoFlushingObjectWriter_1_SBTest {

    @Test
    public void testNewAutoFlushingObjectWriter() throws Exception {
        // Arrange: a destination stream and the factory under test
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();

        // Act: create the AutoFlushingObjectWriter
        // The factory returns an ObjectWriter; the concrete implementation is
        // ObjectWriterFactory.AutoFlushingObjectWriter (package‑private), so we
        // use the public interface type here.
        ObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Assert: writer is not null
        assertNotNull("Factory should return a non‑null writer", writer);

        // Use reflection to verify internal state (ObjectOutputStream and reset frequency)
        Class<?> writerClass = writer.getClass();

        // Verify the wrapped ObjectOutputStream
        Field oosField = writerClass.getDeclaredField("objectOutputStream");
        oosField.setAccessible(true);
        Object oos = oosField.get(writer);
        assertTrue("Wrapped stream should be an ObjectOutputStream", oos instanceof ObjectOutputStream);

        // Verify the reset frequency constant
        Field resetFreqField = writerClass.getDeclaredField("resetFrequency");
        resetFreqField.setAccessible(true);
        int resetFrequency = (int) resetFreqField.get(writer);
        assertEquals("Reset frequency must match CoreConstants.OOS_RESET_FREQUENCY",
                CoreConstants.OOS_RESET_FREQUENCY, resetFrequency);

        // Additional functional check: write an object and read it back
        String payload = "logback-test";
        writer.writeObject(payload);
        writer.flush(); // ensure data is pushed to the underlying stream

        // Read the object back from the byte array
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()));
        Object readBack = ois.readObject();

        assertEquals("The object read back must equal the object written", payload, readBack);
    }
}
