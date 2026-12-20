package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ObjectWriterFactory_newAutoFlushingObjectWriter_1_SBTest {

    @Test
    public void testNewAutoFlushingObjectWriter() throws Exception {
        // Arrange
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act
        // The concrete writer class is package‑private, so we use the public
        // ObjectWriter interface returned by the factory.
        ObjectWriterFactory.ObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Assert – writer is created
        assertNotNull("Writer should not be null", writer);

        // Assert – internal reset frequency matches the constant.
        // The field is declared in the concrete implementation (AutoFlushingObjectWriter),
        // which we can reach via reflection on the actual runtime class.
        Field resetFreqField = writer.getClass().getDeclaredField("resetFrequency");
        resetFreqField.setAccessible(true);
        int resetFrequency = (int) resetFreqField.get(writer);
        assertEquals("Reset frequency should match CoreConstants.OOS_RESET_FREQUENCY",
                CoreConstants.OOS_RESET_FREQUENCY, resetFrequency);

        // Write a test object and verify it can be read back (auto‑flushing)
        String testString = "logback-test";
        writer.writeObject(testString);
        // No explicit flush needed – AutoFlushingObjectWriter flushes after each write

        // Verify the object was correctly serialized
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        Object readObject = ois.readObject();

        assertEquals("The deserialized object should equal the original", testString, readObject);
    }
}
