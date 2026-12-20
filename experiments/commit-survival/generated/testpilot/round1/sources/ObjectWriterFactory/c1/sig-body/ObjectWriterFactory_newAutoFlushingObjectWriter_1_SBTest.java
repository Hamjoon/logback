package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.*;

public class ObjectWriterFactory_newAutoFlushingObjectWriter_1_SBTest {

    @Test
    public void testNewAutoFlushingObjectWriter() throws Exception {
        // Arrange: a byte‑array stream to capture the output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();

        // Act: create the AutoFlushingObjectWriter
        ObjectWriterFactory.AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Assert: the returned instance is of the expected inner type
        assertTrue(writer instanceof ObjectWriterFactory.AutoFlushingObjectWriter);

        // Write a simple object, flush and close the writer
        String payload = "test-payload";
        writer.writeObject(payload);
        writer.flush();
        writer.close();

        // Verify that the written object can be read back correctly
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        Object read = ois.readObject();
        ois.close();
        assertEquals(payload, read);

        // Verify that the reset frequency inside the writer matches the constant
        java.lang.reflect.Field freqField = writer.getClass().getDeclaredField("resetFrequency");
        freqField.setAccessible(true);
        int actualFreq = (int) freqField.get(writer);
        assertEquals(CoreConstants.OOS_RESET_FREQUENCY, actualFreq);
    }
}
