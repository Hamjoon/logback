package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ObjectInputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests {@link ObjectWriterFactory#newAutoFlushingObjectWriter(java.io.OutputStream)}.
 */
public class ObjectWriterFactory_newAutoFlushingObjectWriter_1_SBDTest {

    @Test
    public void testNewAutoFlushingObjectWriter() throws Exception {
        // Arrange
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act
        Object writer = factory.newAutoFlushingObjectWriter(baos);

        // Assert – non‑null and correct type
        assertNotNull("Factory must return a non‑null writer", writer);
        assertTrue("Writer must be an AutoFlushingObjectWriter",
                writer instanceof ch.qos.logback.core.net.AutoFlushingObjectWriter);

        // Assert – reset frequency is set to the constant defined in CoreConstants
        Field resetFreqField = writer.getClass().getDeclaredField("resetFrequency");
        resetFreqField.setAccessible(true);
        int actualResetFreq = (int) resetFreqField.get(writer);
        assertEquals("Reset frequency must match CoreConstants.OOS_RESET_FREQUENCY",
                CoreConstants.OOS_RESET_FREQUENCY, actualResetFreq);

        // Use reflection to invoke writeObject and flush on the writer
        Method writeObjectMethod = writer.getClass().getMethod("writeObject", Object.class);
        Method flushMethod = writer.getClass().getMethod("flush");

        String payload = "logback-test-string";
        writeObjectMethod.invoke(writer, payload);
        flushMethod.invoke(writer);

        // Verify that the object can be read back correctly
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        Object readBack = ois.readObject();

        assertEquals("The object read back must be identical to the one written",
                payload, readBack);
    }
}
