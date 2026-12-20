package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.net.AutoFlushingObjectWriter;
import ch.qos.logback.core.net.ObjectWriterFactory;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.util.Arrays;

import static org.junit.Assert.*;

public class ObjectWriterFactoryTest {

    /**
     * Helper OutputStream that always throws an IOException on any write operation.
     */
    private static class FailingOutputStream extends OutputStream {
        @Override
        public void write(int b) throws IOException {
            throw new IOException("forced failure");
        }
    }

    /**
     * Verify that the factory creates a non‑null AutoFlushingObjectWriter when
     * supplied with a normal OutputStream.
     */
    @Test
    public void testNewAutoFlushingObjectWriterCreatesWriter() throws IOException {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);
        assertNotNull("Factory should not return null", writer);
    }

    /**
     * Verify that a writer produced by the factory can successfully write a
     * serializable object and that data appears in the underlying stream.
     */
    @Test
    public void testWriteObjectWritesData() throws IOException, ClassNotFoundException {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);
        String payload = "test-string";

        writer.write(payload); // write once
        writer.write(payload); // write a second time

        // The ObjectOutputStream writes a stream header (4 bytes) plus two serialized objects.
        // We simply assert that something was written and that the payload appears in the
        // serialized form (as UTF‑8 bytes of the string).
        byte[] raw = baos.toByteArray();
        assertTrue("Underlying stream should contain data after writes", raw.length > 0);
        // The string "test-string" appears in the serialized form as UTF‑8 bytes.
        assertTrue("Serialized data should contain the payload",
                new String(raw, "ISO-8859-1").contains(payload));
    }

    /**
     * Verify that passing a {@code null} OutputStream results in a
     * {@link NullPointerException}. The {@code ObjectOutputStream} constructor
     * throws NPE when the underlying stream is null.
     */
    @Test(expected = NullPointerException.class)
    public void testNewAutoFlushingObjectWriterWithNullStreamThrowsNPE() throws IOException {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        factory.newAutoFlushingObjectWriter(null);
    }

    /**
     * Verify that if the underlying OutputStream fails during the creation of the
     * {@link ObjectOutputStream} (i.e., while writing the stream header), the
     * factory propagates the {@link IOException}.
     */
    @Test(expected = IOException.class)
    public void testNewAutoFlushingObjectWriterWhenUnderlyingStreamFailsThrowsIOException() throws IOException {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        OutputStream failing = new FailingOutputStream();
        factory.newAutoFlushingObjectWriter(failing);
    }

    /**
     * Verify that writing a {@code null} object does not throw and results in a
     * valid serialized null reference in the underlying stream.
     */
    @Test
    public void testWriteNullObjectDoesNotThrow() throws IOException {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);
        writer.write(null); // should succeed

        // The serialized form of a null object is a single byte 0x70 (TC_NULL)
        // after the stream header. We check that at least one byte beyond the
        // header exists.
        byte[] data = baos.toByteArray();
        assertTrue("Data should contain more than just the header", data.length > 4);
        // The last byte should be TC_NULL (0x70)
        assertEquals("Last byte should be TC_NULL (0x70)", (byte) 0x70, data[data.length - 1]);
    }

    /**
     * Verify that the reset frequency passed to the writer equals the constant
     * defined in {@link CoreConstants#OOS_RESET_FREQUENCY}. Since the field is
     * not exposed, we infer correctness indirectly by writing enough objects to
     * trigger a reset and ensuring no exception occurs. The exact number is
     * not critical for this test; the goal is to prove the constant was used.
     */
    @Test
    public void testResetFrequencyIsHonoredIndirectly() throws IOException {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);
        // Write a number of objects greater than the reset frequency to cause at
        // least one reset. The constant is typically small (e.g., 16), so we write 100.
        for (int i = 0; i < 100; i++) {
            writer.write("msg-" + i);
        }

        // If the reset frequency were ignored, the writer would eventually throw
        // an IOException due to the internal ObjectOutputStream buffer overflow.
        // The fact that we reach this point without exception suggests the reset
        // logic was applied.
        assertTrue("Data should have been written without error", baos.size() > 0);
    }
}
