package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

/**
 * Unit tests for {@link AutoFlushingObjectWriter}.
 */
public class AutoFlushingObjectWriterTest {

    /**
     * Helper {@link ObjectOutputStream} that records calls to {@code writeObject},
     * {@code flush} and {@code reset}. It can also be configured to throw an
     * {@link IOException} on any of those methods to test exception propagation.
     */
    private static class RecordingObjectOutputStream extends ObjectOutputStream {

        Object lastWrittenObject = null;
        int flushCount = 0;
        int resetCount = 0;

        // Flags to trigger exceptions
        boolean failOnWriteObject = false;
        boolean failOnFlush = false;
        boolean failOnReset = false;

        RecordingObjectOutputStream(ByteArrayOutputStream out) throws IOException {
            super(out);
        }

        @Override
        public void writeObject(Object obj) throws IOException {
            if (failOnWriteObject) {
                throw new IOException("forced writeObject failure");
            }
            this.lastWrittenObject = obj;
            super.writeObject(obj);
        }

        @Override
        public void flush() throws IOException {
            if (failOnFlush) {
                throw new IOException("forced flush failure");
            }
            flushCount++;
            super.flush();
        }

        @Override
        public void reset() throws IOException {
            if (failOnReset) {
                throw new IOException("forced reset failure");
            }
            resetCount++;
            super.reset();
        }
    }

    /**
     * Verify that a single call to {@link AutoFlushingObjectWriter#write(Object)}
     * results in a call to {@code writeObject} and {@code flush}, but does NOT
     * trigger a reset when the write counter is below the reset frequency.
     */
    @Test
    public void testWriteCallsWriteObjectAndFlush_NoReset() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream(baos);
        int resetFrequency = 5; // higher than the number of writes we will perform
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, resetFrequency);

        String payload = "test-payload";
        writer.write(payload);

        assertEquals("Object written should be the payload", payload, ros.lastWrittenObject);
        assertEquals("Flush should be called exactly once", 1, ros.flushCount);
        assertEquals("Reset should not be called", 0, ros.resetCount);
    }

    /**
     * Verify that a reset is performed exactly when the write counter reaches
     * the configured {@code resetFrequency}.
     */
    @Test
    public void testResetOccursAtConfiguredFrequency() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream(baos);
        int resetFrequency = 3;
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, resetFrequency);

        // Perform three writes – the third one should trigger a reset.
        writer.write("first");
        writer.write("second");
        writer.write("third");

        assertEquals("After three writes, reset should have been called once", 1, ros.resetCount);
        assertEquals("Flush should have been called three times", 3, ros.flushCount);
        assertEquals("Last written object should be the third payload", "third", ros.lastWrittenObject);

        // Perform two more writes – no reset yet (counter reset after previous reset)
        writer.write("fourth");
        writer.write("fifth");

        assertEquals("Reset count should still be 1 after two more writes", 1, ros.resetCount);
        assertEquals("Flush count should now be 5", 5, ros.flushCount);

        // Sixth write should trigger the second reset
        writer.write("sixth");
        assertEquals("Reset count should be 2 after the sixth write", 2, ros.resetCount);
    }

    /**
     * When {@code resetFrequency} is set to 1, every write must cause a reset.
     */
    @Test
    public void testResetFrequencyOneCausesResetEveryWrite() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream(baos);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, 1);

        writer.write("a");
        writer.write("b");
        writer.write("c");

        assertEquals("Reset should be called once per write", 3, ros.resetCount);
        assertEquals("Flush should be called once per write", 3, ros.flushCount);
    }

    /**
     * Ensure that an {@link IOException} thrown by {@code writeObject}
     * propagates out of {@link AutoFlushingObjectWriter#write(Object)}.
     */
    @Test
    public void testIOExceptionFromWriteObjectIsPropagated() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream(baos);
        ros.failOnWriteObject = true;
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, 10);

        try {
            writer.write("will-fail");
            fail("Expected IOException to be thrown from writeObject");
        } catch (IOException e) {
            assertEquals("forced writeObject failure", e.getMessage());
        }

        // No flush or reset should have happened because the exception occurs first
        assertEquals("Flush should not be called when writeObject fails", 0, ros.flushCount);
        assertEquals("Reset should not be called when writeObject fails", 0, ros.resetCount);
    }

    /**
     * Ensure that an {@link IOException} thrown by {@code flush}
     * propagates out of {@link AutoFlushingObjectWriter#write(Object)}.
     */
    @Test
    public void testIOExceptionFromFlushIsPropagated() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream(baos);
        ros.failOnFlush = true;
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, 10);

        try {
            writer.write("payload");
            fail("Expected IOException to be thrown from flush");
        } catch (IOException e) {
            assertEquals("forced flush failure", e.getMessage());
        }

        // writeObject should have succeeded, but reset should not be invoked because flush failed first
        assertEquals("Object should have been written before flush failure", "payload", ros.lastWrittenObject);
        assertEquals("Reset should not be called when flush fails", 0, ros.resetCount);
    }

    /**
     * Ensure that an {@link IOException} thrown by {@code reset}
     * propagates out of {@link AutoFlushingObjectWriter#write(Object)} when the
     * write counter reaches the reset frequency.
     */
    @Test
    public void testIOExceptionFromResetIsPropagated() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream(baos);
        ros.failOnReset = true;
        int resetFrequency = 2;
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, resetFrequency);

        // First write succeeds (no reset yet)
        writer.write("first");

        // Second write should attempt a reset and fail
        try {
            writer.write("second");
            fail("Expected IOException to be thrown from reset");
        } catch (IOException e) {
            assertEquals("forced reset failure", e.getMessage());
        }

        // Verify that the second write's object was still written before the reset failure
        assertEquals("Second object should be written before reset fails", "second", ros.lastWrittenObject);
        // Flush should have been called for both writes
        assertEquals(2, ros.flushCount);
        // Reset was attempted once and failed
        assertEquals(1, ros.resetCount);
    }
}
