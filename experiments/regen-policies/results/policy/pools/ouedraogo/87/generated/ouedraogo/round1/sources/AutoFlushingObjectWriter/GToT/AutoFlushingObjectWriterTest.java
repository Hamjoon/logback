package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.*;

public class AutoFlushingObjectWriterTest {

    /**
     * Helper ObjectOutputStream that records how many times {@code flush()}
     * and {@code reset()} have been invoked. It writes to an in‑memory
     * {@link ByteArrayOutputStream} so that the serialized objects can be read
     * back for verification.
     */
    private static class RecordingObjectOutputStream extends ObjectOutputStream {
        private final ByteArrayOutputStream baos;
        int flushCount = 0;
        int resetCount = 0;

        RecordingObjectOutputStream() throws IOException {
            this(new ByteArrayOutputStream());
        }

        RecordingObjectOutputStream(ByteArrayOutputStream baos) throws IOException {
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
     * Basic functionality test – ensures that {@code write(Object)} actually
     * writes the object, flushes the stream and does **not** trigger a reset
     * when the reset frequency is larger than the number of writes performed.
     */
    @Test
    public void testWriteWritesObjectAndFlushes() throws Exception {
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream();
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, 10);

        String payload = "hello‑world";
        writer.write(payload);

        // verify that the object was really written
        ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(ros.getBaos().toByteArray()));
        Object read = ois.readObject();
        assertEquals(payload, read);

        // verify that flush was called exactly once
        assertEquals(1, ros.flushCount);
        // reset should not have been called because we wrote only once
        assertEquals(0, ros.resetCount);
    }

    /**
     * Verify that a {@code null} reference can be written without throwing
     * and can be read back as {@code null}.
     */
    @Test
    public void testWriteNullObject() throws Exception {
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream();
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, 5);

        writer.write(null);

        ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(ros.getBaos().toByteArray()));
        Object read = ois.readObject();
        assertNull(read);

        assertEquals(1, ros.flushCount);
        assertEquals(0, ros.resetCount);
    }

    /**
     * When the number of writes reaches the configured {@code resetFrequency},
     * the underlying {@link ObjectOutputStream} must be reset exactly once and
     * the internal counter must start over.
     */
    @Test
    public void testResetOccursAtExactFrequency() throws Exception {
        int frequency = 3;
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream();
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, frequency);

        // first write – no reset
        writer.write("first");
        assertEquals(0, ros.resetCount);

        // second write – still no reset
        writer.write("second");
        assertEquals(0, ros.resetCount);

        // third write – should trigger reset
        writer.write("third");
        assertEquals(1, ros.resetCount);

        // fourth write – counter has been cleared, so no reset yet
        writer.write("fourth");
        assertEquals(1, ros.resetCount);

        // fifth write – still no reset
        writer.write("fifth");
        assertEquals(1, ros.resetCount);

        // sixth write – second reset
        writer.write("sixth");
        assertEquals(2, ros.resetCount);
    }

    /**
     * Ensure that a reset does **not** happen before the configured frequency.
     */
    @Test
    public void testNoResetBeforeFrequency() throws Exception {
        int frequency = 5;
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream();
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, frequency);

        for (int i = 0; i < frequency - 1; i++) {
            writer.write(i);
        }
        assertEquals("reset should not have been called yet", 0, ros.resetCount);
    }

    /**
     * Edge case: a resetFrequency of {@code 0} means that the stream should be
     * reset after **every** write (because the counter is incremented before the
     * comparison). The implementation does not forbid this value, so we verify
     * the behaviour.
     */
    @Test
    public void testZeroResetFrequencyResetsEveryWrite() throws Exception {
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream();
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, 0);

        writer.write("a");
        assertEquals(1, ros.resetCount);

        writer.write("b");
        assertEquals(2, ros.resetCount);
    }

    /**
     * If the underlying {@link ObjectOutputStream} is closed, any subsequent
     * call to {@code write(Object)} must propagate the {@link IOException}
     * thrown by the stream.
     */
    @Test(expected = IOException.class)
    public void testWriteThrowsWhenUnderlyingStreamClosed() throws Exception {
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream();
        ros.close(); // close the stream to provoke an IOException on write
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, 2);
        writer.write("should fail");
    }

    /**
     * Confirm that {@code flush()} is invoked for every call to {@code write},
     * even when a reset also occurs in the same call.
     */
    @Test
    public void testFlushOccursEvenWhenResetHappens() throws Exception {
        int frequency = 2;
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream();
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, frequency);

        // first write – only flush
        writer.write("x");
        assertEquals(1, ros.flushCount);
        assertEquals(0, ros.resetCount);

        // second write – flush *and* reset
        writer.write("y");
        assertEquals(2, ros.flushCount);
        assertEquals(1, ros.resetCount);
    }
}
