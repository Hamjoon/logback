package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ObjectInputStream;
import java.lang.reflect.Field;

/**
 * Tests for {@link ObjectWriterFactory#newAutoFlushingObjectWriter(java.io.OutputStream)}.
 */
public class ObjectWriterFactory_newAutoFlushingObjectWriter_1_SBDTest {

    @Test
    public void testNewAutoFlushingObjectWriter() throws Exception {
        // Arrange: create a factory and a destination stream
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act: obtain the writer from the factory
        // The factory returns an ObjectWriter; we keep the reference as such
        ObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Assert: writer is not null and of the expected concrete type
        assertNotNull("Factory should return a non‑null writer", writer);
        assertTrue("Writer should be an instance of AutoFlushingObjectWriter",
                writer instanceof AutoFlushingObjectWriter);

        // Write a test object and close the writer
        String testString = "logback-test";
        writer.writeObject(testString);
        writer.flush();
        writer.close();

        // Verify that the object can be read back correctly
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()));
        Object readObject = ois.readObject();
        assertEquals("The object read back must equal the one written", testString, readObject);
        ois.close();

        // Verify that the reset frequency inside the writer matches the constant
        // Use the concrete class (AutoFlushingObjectWriter) for reflection
        Class<?> concreteClass = writer.getClass();
        Field resetFreqField = concreteClass.getDeclaredField("resetFrequency");
        resetFreqField.setAccessible(true);
        int actualResetFreq = (int) resetFreqField.get(writer);
        assertEquals("Reset frequency should be set to CoreConstants.OOS_RESET_FREQUENCY",
                CoreConstants.OOS_RESET_FREQUENCY, actualResetFreq);
    }
}
