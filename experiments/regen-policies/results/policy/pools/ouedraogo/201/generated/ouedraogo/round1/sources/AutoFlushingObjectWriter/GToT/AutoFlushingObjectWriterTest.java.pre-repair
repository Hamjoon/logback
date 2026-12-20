package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;

public class AutoFlushingObjectWriterTest {

    /**
     * A concrete {@link ObjectOutputStream} that records calls to {@code flush()}
     * and {@code reset()} while still performing real serialization.
     */
    private static class RecordingObjectOutputStream extends ObjectOutputStream {
        private final ByteArrayOutputStream baos;
        private int resetCount = 0;
        private boolean flushed = false;

        RecordingObjectOutputStream() throws IOException {
            super(new ByteArrayOutputStream());
            this.baos = (ByteArrayOutputStream) super.out; // ‘out’ is protected in ObjectOutputStream
        }

        @Override
        public void reset() throws IOException {
            resetCount++;
            super.reset();
        }

        @Override
        public void flush() throws IOException {
            flushed = true;
            super.flush();
        }

        byte[] toByteArray() {
            return baos.toByteArray();
        }

        int getResetCount() {
            return resetCount;
        }

        boolean isFlushed() {
            return flushed;
        }

        void clearFlushed() {
            flushed = false;
        }
    }

    /**
     * An {@link ObjectOutputStream} that always throws an {@link IOException}
     * when {@code writeObject} is invoked – used to test exception propagation.
     */
    private static class FailingObjectOutputStream extends ObjectOutputStream {
        FailingObjectOutputStream() throws IOException {
            super(new ByteArrayOutputStream());
        }

        @Override
        public void writeObject(Object obj) throws IOException {
            throw new IOException("forced failure");
        }
    }

    /**
     * 1. Basic functionality – the object is serialized, the stream is flushed,
     *    and no reset occurs when the reset frequency is larger than the number
     *    of writes performed.
     */
    @Test
    public void testWriteSerializesObjectAndFlushes() throws Exception {
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream();
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, 10);

        String payload = "test-string";
        writer.write(payload);

        // verify that flush was called
        assertTrue("Stream should be flushed after write()", ros.isFlushed());

        // verify that something was written (non‑empty byte array)
        byte[] data = ros.toByteArray();
        assertTrue("Serialized data must not be empty", data.length > 0);

        // deserialize and check the payload
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(data));
        Object readBack = ois.readObject();
        assertEquals("Deserialized object must equal original", payload, readBack);
    }

    /**
     * 2. Verify that a reset is performed exactly when the configured frequency is
     *    reached. Here the frequency is 2, so after the second write a reset must
     *    have happened and the internal counter must be cleared.
     */
    @Test
    public void testResetTriggeredAtFrequency() throws Exception {
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream();
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, 2);

        writer.write("first");
        assertEquals("No reset after first write", 0, ros.getResetCount());

        ros.clearFlushed(); // reset flushed flag for clearer assertions
        writer.write("second");
        assertEquals("Reset must be invoked after reaching frequency", 1, ros.getResetCount());
        assertTrue("Stream should be flushed after second write", ros.isFlushed());
    }

    /**
     * 3. Ensure that no reset occurs before the reset frequency is reached.
     */
    @Test
    public void testNoResetBeforeFrequency() throws Exception {
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream();
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, 5);

        writer.write("a");
        writer.write("b");
        writer.write("c"); // 3 writes, frequency is 5

        assertEquals("Reset must not be called before frequency is met", 0, ros.getResetCount());
    }

    /**
     * 4. Writing a {@code null} reference is legal for {@link ObjectOutputStream};
     *    the writer must forward it without throwing.
     */
    @Test
    public void testWriteNullObject() throws Exception {
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream();
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, 3);

        writer.write(null);

        // deserialize and verify that the read object is null
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(ros.toByteArray()));
        Object readBack = ois.readObject();
        assertNull("Deserialized object should be null", readBack);
    }

    /**
     * 5. Propagation of {@link IOException} from the underlying stream – the writer
     *    must not swallow the exception.
     */
    @Test(expected = IOException.class)
    public void testWritePropagatesIOException() throws Exception {
        FailingObjectOutputStream failingStream = new FailingObjectOutputStream();
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(failingStream, 1);

        // This call must throw the IOException defined in FailingObjectOutputStream
        writer.write("any");
    }

    /**
     * 6. Edge case: resetFrequency of 1 causes a reset on *every* write.
     */
    @Test
    public void testResetFrequencyOneResetsEveryWrite() throws Exception {
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream();
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, 1);

        writer.write("first");
        assertEquals("Reset should be called after first write", 1, ros.getResetCount());

        writer.write("second");
        assertEquals("Reset should be called after second write", 2, ros.getResetCount());
    }

    /**
     * 7. Edge case: very large resetFrequency (e.g., Integer.MAX_VALUE) – ensure
     *    that no reset occurs even after several writes.
     */
    @Test
    public void testVeryLargeResetFrequency() throws Exception {
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream();
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, Integer.MAX_VALUE);

        for (int i = 0; i < 100; i++) {
            writer.write(i);
        }
        assertEquals("Reset must not happen when frequency is Integer.MAX_VALUE", 0, ros.getResetCount());
    }
}
