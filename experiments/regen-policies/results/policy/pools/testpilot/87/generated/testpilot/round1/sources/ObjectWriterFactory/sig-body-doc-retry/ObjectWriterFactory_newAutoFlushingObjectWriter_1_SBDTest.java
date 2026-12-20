package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;

/**
 * Tests {@link ObjectWriterFactory#newAutoFlushingObjectWriter(java.io.OutputStream)}.
 */
public class ObjectWriterFactory_newAutoFlushingObjectWriter_1_SBDTest {

    @Test
    public void testNewAutoFlushingObjectWriter() throws Exception {
        // Arrange
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act – the factory returns an ObjectOutputStream (actually a private
        // AutoFlushingObjectWriter implementation)
        ObjectOutputStream writer = (ObjectOutputStream) factory.newAutoFlushingObjectWriter(baos);

        // -----------------------------------------------------------------
        // Basic sanity checks
        // -----------------------------------------------------------------
        assertNotNull("Factory must return a non‑null writer", writer);

        // The concrete class is a private inner class named AutoFlushingObjectWriter.
        // We only need to verify that the class name contains that identifier.
        String concreteClassName = writer.getClass().getSimpleName();
        assertTrue("Writer must be an AutoFlushingObjectWriter implementation",
                concreteClassName.contains("AutoFlushingObjectWriter"));

        // -----------------------------------------------------------------
        // Verify the reset frequency field is initialised correctly
        // -----------------------------------------------------------------
        Field resetFreqField = writer.getClass().getDeclaredField("resetFrequency");
        resetFreqField.setAccessible(true);
        int actualResetFreq = (int) resetFreqField.get(writer);
        assertEquals("Reset frequency must match CoreConstants.OOS_RESET_FREQUENCY",
                CoreConstants.OOS_RESET_FREQUENCY, actualResetFreq);

        // -----------------------------------------------------------------
        // Write an object and flush – using the real API (no reflection needed)
        // -----------------------------------------------------------------
        String payload = "logback-test-string";
        writer.writeObject(payload);
        writer.flush();

        // -----------------------------------------------------------------
        // Read the object back and verify it matches the original payload
        // -----------------------------------------------------------------
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        try (ObjectInputStream ois = new ObjectInputStream(bais)) {
            Object readBack = ois.readObject();
            assertEquals("The object read back must be identical to the one written",
                    payload, readBack);
        }
    }
}
