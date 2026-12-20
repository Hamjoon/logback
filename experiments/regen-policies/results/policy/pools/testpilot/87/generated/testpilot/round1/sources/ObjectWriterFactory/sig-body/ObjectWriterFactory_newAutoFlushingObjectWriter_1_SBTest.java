package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Tests for {@link ObjectWriterFactory#newAutoFlushingObjectWriter(java.io.OutputStream)}.
 */
public class ObjectWriterFactory_newAutoFlushingObjectWriter_1_SBTest {

    @Test
    public void testNewAutoFlushingObjectWriter() throws Exception {
        // Arrange
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act
        ObjectWriterFactory.AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Assert – writer is created and of the expected type
        assertNotNull("Writer should not be null", writer);
        assertTrue("Writer should be an instance of AutoFlushingObjectWriter",
                writer instanceof ObjectWriterFactory.AutoFlushingObjectWriter);

        // Assert – reset frequency is set to the constant defined in CoreConstants
        Field resetFreqField = writer.getClass().getDeclaredField("resetFrequency");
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
