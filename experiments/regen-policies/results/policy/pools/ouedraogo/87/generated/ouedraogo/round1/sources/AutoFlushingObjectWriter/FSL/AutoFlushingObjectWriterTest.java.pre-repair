package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Unit tests for {@link AutoFlushingObjectWriter}.
 *
 * The tests use a small {@link CountingObjectOutputStream} that extends
 * {@link ObjectOutputStream} and records calls to {@code flush()} and
 * {@code reset()}.  This allows us to verify that {@link AutoFlushingObjectWriter}
 * correctly delegates to the underlying stream and respects the {@code resetFrequency}
 * contract.
 */
public class AutoFlushingObjectWriterTest {

    /**
     * Helper stream that counts how many times {@code flush()} and {@code reset()}
     * have been invoked.  It also keeps the underlying {@link ByteArrayOutputStream}
     * so that the serialized payload can be inspected.
     */
    private static class CountingObjectOutputStream extends ObjectOutputStream {
        private final ByteArrayOutputStream baos;
        int flushCount = 0;
        int resetCount = 0;

        CountingObjectOutputStream(ByteArrayOutputStream baos) throws IOException {
            super(baos);
            this.baos = baos;
        }

        @Override
        public void flush() throws IOException {
            flushCount++;
            super.flush();
        }

        @Override
        public void reset() throws IOException {
            resetCount++;
            super.reset();
        }

        ByteArrayOutputStream getBaos() {
            return baos;
        }
    }

    /**
     * Verify that a normal write results in:
     * <ul>
     *   <li>the object being serialized (the byte array grows)</li>
     *   <li>the stream being flushed exactly once</li>
     *   <li>no reset occurring when the reset frequency is larger than the number of writes</li>
     * </ul>
     */
    @Test
    public void testWriteCallsFlushAndSerializesObject() throws IOException, ClassNotFoundException {
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        CountingObjectOutputStream cos = new CountingObjectOutputStream(raw);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(cos, 10); // high resetFrequency

        String payload = "hello‑world";
        writer.write(payload);

        // The underlying byte array must contain data (the serialized form of the string)
        assertTrue("Serialized data should not be empty", raw.size() > 0);

        // Exactly one flush should have been performed
        assertEquals("flush() should be called once per write()", 1, cos.flushCount);

        // No reset should have happened because we wrote fewer objects than resetFrequency
        assertEquals("reset() should not be called yet", 0, cos.resetCount);

        // Deserialize the data and verify that the object round‑trips correctly
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(raw.toByteArray()))) {
            Object read = ois.readObject();
            assertEquals("Deserialized object must equal the original", payload, read);
        }
    }

    /**
     * Verify that {@code reset()} is triggered exactly when the number of writes
     * reaches the configured {@code resetFrequency}.
     */
    @Test
    public void testResetCalledAfterSpecifiedFrequency() throws IOException {
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        CountingObjectOutputStream cos = new CountingObjectOutputStream(raw);
        int resetFrequency = 2;
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(cos, resetFrequency);

        // First write – no reset yet
        writer.write("first");
        assertEquals("After 1st write: resetCount", 0, cos.resetCount);

        // Second write – should trigger a reset
        writer.write("second");
        assertEquals("After 2nd write: resetCount", 1, cos.resetCount);

        // Third write – counter has been reset to 0, so no reset yet
        writer.write("third");
        assertEquals("After 3rd write: resetCount", 1, cos.resetCount);

        // Fourth write – reaches the frequency again, second reset
        writer.write("fourth");
        assertEquals("After 4th write: resetCount", 2, cos.resetCount);
    }

    /**
     * When the reset frequency is {@code 1} every write must cause a reset.
     */
    @Test
    public void testResetEveryWriteWhenFrequencyIsOne() throws IOException {
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        CountingObjectOutputStream cos = new CountingObjectOutputStream(raw);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(cos, 1);

        writer.write("a");
        writer.write("b");
        writer.write("c");

        // Three writes → three resets
        assertEquals("reset() should be called once per write when frequency==1", 3, cos.resetCount);
        // Flush is called once per write as well
        assertEquals("flush() should be called once per write", 3, cos.flushCount);
    }

    /**
     * Writing {@code null} must still result in a call to {@code writeObject},
     * a flush, and the appropriate reset handling.
     */
    @Test
    public void testWriteNullObject() throws IOException, ClassNotFoundException {
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        CountingObjectOutputStream cos = new CountingObjectOutputStream(raw);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(cos, 5);

        writer.write(null);

        // The stream should contain at least the TC_NULL marker (0x70)
        assertTrue("Serialized data for null should not be empty", raw.size() > 0);
        assertEquals("flush() should be called once for null write", 1, cos.flushCount);
        assertEquals("reset() should not be called yet for null write", 0, cos.resetCount);

        // Verify that deserialization yields null
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(raw.toByteArray()))) {
            Object read = ois.readObject();
            assertNull("Deserialized object must be null", read);
        }
    }

    /**
     * Edge case: a reset frequency of {@code 0} forces a reset on *every* write.
     * The implementation treats {@code ++writeCounter >= 0} as always true,
     * so we expect a reset after each write.
     */
    @Test
    public void testZeroResetFrequencyTriggersResetEveryWrite() throws IOException {
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        CountingObjectOutputStream cos = new CountingObjectOutputStream(raw);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(cos, 0);

        writer.write("one");
        writer.write("two");

        // Two writes → two resets
        assertEquals("reset() should be called for each write when frequency==0", 2, cos.resetCount);
        assertEquals("flush() should still be called for each write", 2, cos.flushCount);
    }
}
