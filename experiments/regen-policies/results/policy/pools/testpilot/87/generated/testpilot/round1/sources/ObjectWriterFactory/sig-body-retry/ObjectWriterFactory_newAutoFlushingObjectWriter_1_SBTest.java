package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;

/**
 * Tests for {@link ObjectWriterFactory#newAutoFlushingObjectWriter(java.io.OutputStream)}.
 *
 * The original test tried to reference the inner class {@code AutoFlushingObjectWriter}
 * directly, but that class is package‑private.  The factory method actually returns
 * the {@link ObjectWriter} interface, so the test now works with the public type
 * and uses reflection only to verify the internal {@code resetFrequency} field.
 */
public class ObjectWriterFactory_newAutoFlushingObjectWriter_1_SBTest {

    @Test
    public void testNewAutoFlushingObjectWriter() throws Exception {
        // Arrange
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act – the factory returns the public ObjectWriter interface
        ObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Assert – writer is created
        assertNotNull("Writer should not be null", writer);

        // Assert – the concrete implementation is the expected inner class
        Class<?> implClass = writer.getClass();
        assertTrue("Implementation should be AutoFlushingObjectWriter",
                implClass.getSimpleName().contains("AutoFlushingObjectWriter"));

        // Assert – reset frequency is set to the constant defined in CoreConstants
        Field resetFreqField = implClass.getDeclaredField("resetFrequency");
        resetFreqField.setAccessible(true);
        int actualResetFreq = resetFreqField.getInt(writer);
        assertEquals("Reset frequency should match CoreConstants.OOS_RESET_FREQUENCY",
                CoreConstants.OOS_RESET_FREQUENCY, actualResetFreq);

        // Assert – writing an object actually writes data to the underlying stream
        String testString = "logback-test";
        writer.writeObject(testString);
        writer.flush(); // ensure data is flushed to the ByteArrayOutputStream

        byte[] writtenBytes = baos.toByteArray();
        assertTrue("Data should have been written to the underlying OutputStream",
                writtenBytes.length > 0);
    }
}
