package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ObjectWriterFactory_newAutoFlushingObjectWriter_1_SBDTest {

    @Test
    public void testNewAutoFlushingObjectWriter() throws Exception {
        // Arrange: a byte array stream to capture the serialized data
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act: create the writer via the factory
        ObjectWriterFactory factory = new ObjectWriterFactory();
        // The factory actually returns an ObjectOutputStream (the concrete type is
        // AutoFlushingObjectWriter, but the public API is ObjectOutputStream)
        ObjectOutputStream writer = factory.newAutoFlushingObjectWriter(baos);

        // Verify that a non‑null writer is returned
        assertNotNull("Factory should return a non‑null writer", writer);

        // Write a simple object and close the writer (which also closes the underlying stream)
        String expected = "logback-test-string";
        writer.writeObject(expected);
        writer.close();

        // Assert: the data written can be read back correctly
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        Object actual = ois.readObject();
        ois.close();

        assertEquals("The object read back must match the one written", expected, actual);

        // Additional sanity check: the writer should have been configured with the
        // reset frequency defined in CoreConstants.
        // The reset frequency is stored in a private field named "resetFrequency"
        // inside the concrete AutoFlushingObjectWriter implementation.
        Field resetFreqField = writer.getClass().getDeclaredField("resetFrequency");
        resetFreqField.setAccessible(true);
        int resetFrequency = (int) resetFreqField.get(writer);

        assertEquals("Writer should use the reset frequency from CoreConstants",
                CoreConstants.OOS_RESET_FREQUENCY,
                resetFrequency);
    }
}
