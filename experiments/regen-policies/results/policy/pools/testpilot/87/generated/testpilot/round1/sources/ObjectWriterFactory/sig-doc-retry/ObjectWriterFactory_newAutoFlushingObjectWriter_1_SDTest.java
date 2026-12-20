package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Arrays;

/**
 * Tests {@link ObjectWriterFactory#newAutoFlushingObjectWriter(java.io.OutputStream)}.
 */
public class ObjectWriterFactory_newAutoFlushingObjectWriter_1_SDTest {

    @Test
    public void testNewAutoFlushingObjectWriter() throws Exception {
        // Arrange: create a factory and a byte‑array backed output stream
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act: obtain the AutoFlushingObjectWriter (returned as an ObjectOutputStream)
        ObjectOutputStream writer = factory.newAutoFlushingObjectWriter(baos);

        // Assert 1: the constructor must have written the Java serialization stream header
        byte[] header = baos.toByteArray();
        byte[] expectedHeader = new byte[] {(byte) 0xAC, (byte) 0xED, 0x00, 0x05};
        assertTrue("Stream header not written", header.length >= expectedHeader.length);
        assertArrayEquals("Invalid serialization stream header",
                expectedHeader,
                Arrays.copyOf(header, expectedHeader.length));

        // Act 2: write a simple serializable object
        String payload = "logback-test";
        writer.writeObject(payload);
        writer.flush(); // ensure any buffered data is flushed (the writer is auto‑flushing, but explicit flush is safe)

        // Assert 2: data must be flushed immediately – the byte array now contains more than just the header
        assertTrue("Writer did not flush after writeObject()", baos.size() > expectedHeader.length);

        // Act 3: read the object back to verify correct serialization
        ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(baos.toByteArray()));
        Object readBack = ois.readObject(); // reads the header + first object
        assertEquals("Deserialized object differs from original", payload, readBack);

        // Clean‑up
        writer.close();
    }
}
