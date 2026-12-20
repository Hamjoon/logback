package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ObjectInputStream;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Tests for {@link ObjectWriterFactory#newAutoFlushingObjectWriter(java.io.OutputStream)}.
 */
public class ObjectWriterFactory_newAutoFlushingObjectWriter_1_SBDTest {

    @Test
    public void testNewAutoFlushingObjectWriter() throws Exception {
        // Arrange: a real output stream to capture the serialized data
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act: create the writer via the factory
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ObjectWriterFactory.AutoFlushingObjectWriter writer =
                factory.newAutoFlushingObjectWriter(baos);

        // Assert: writer is not null
        assertNotNull("Factory should return a non‑null writer", writer);

        // Assert: the writer's reset frequency matches the constant defined in CoreConstants
        Field resetFreqField = writer.getClass().getDeclaredField("resetFrequency");
        resetFreqField.setAccessible(true);
        int actualResetFreq = (int) resetFreqField.get(writer);
        assertEquals("Reset frequency should be CoreConstants.OOS_RESET_FREQUENCY",
                CoreConstants.OOS_RESET_FREQUENCY, actualResetFreq);

        // Use the writer to serialize a simple object
        String payload = "logback-test";
        writer.writeObject(payload);
        writer.flush(); // ensure data is pushed to the underlying stream

        // Verify that the object can be read back correctly
        try (ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(baos.toByteArray()))) {
            Object read = ois.readObject();
            assertEquals("Deserialized object should equal the original payload",
                    payload, read);
        }

        // Additional sanity check: after writing CoreConstants.OOS_RESET_FREQUENCY
        // objects the writer should have performed a reset. We verify this indirectly
        // by checking that the internal write counter has been reset to zero.
        // (The field name in the implementation is "count".)
        Field countField = writer.getClass().getDeclaredField("count");
        countField.setAccessible(true);
        int countBefore = (int) countField.get(writer);
        // write enough objects to trigger a reset
        for (int i = 0; i < CoreConstants.OOS_RESET_FREQUENCY; i++) {
            writer.writeObject("dummy");
        }
        writer.flush();
        int countAfter = (int) countField.get(writer);
        // After a full cycle the counter should be zero again
        assertEquals("Write counter should be reset after reaching the reset frequency",
                0, countAfter);
        // Ensure the counter was non‑zero before the loop (sanity)
        assertTrue("Write counter should have been non‑zero before the reset",
                countBefore > 0);
    }
}
