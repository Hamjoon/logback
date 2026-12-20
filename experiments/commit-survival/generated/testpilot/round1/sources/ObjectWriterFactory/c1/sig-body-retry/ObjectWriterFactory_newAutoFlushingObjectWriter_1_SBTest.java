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

        // Act: create the AutoFlushingObjectWriter.
        // The factory returns the generic ObjectWriter interface; the concrete
        // implementation is a package‑private inner class, so we must refer to it
        // via the interface type.
        ObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);
        assertNotNull(writer);

        // Verify that the concrete class name contains the expected inner‑class name.
        // This avoids a compile‑time dependency on the non‑public class.
        assertTrue(writer.getClass().getSimpleName().contains("AutoFlushingObjectWriter"));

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

        // Verify that the reset frequency inside the writer matches the constant.
        // The field is declared in the concrete inner class, so we obtain it via reflection.
        java.lang.reflect.Field freqField = writer.getClass().getDeclaredField("resetFrequency");
        freqField.setAccessible(true);
        int actualFreq = (int) freqField.get(writer);
        assertEquals(CoreConstants.OOS_RESET_FREQUENCY, actualFreq);
    }
}
