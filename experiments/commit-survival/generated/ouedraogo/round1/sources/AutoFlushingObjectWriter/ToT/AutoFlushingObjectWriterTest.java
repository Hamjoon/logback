package ch.qos.logback.core.net;

import org.junit.Test;

import java.io.*;

import static org.junit.Assert.*;

public class AutoFlushingObjectWriterTest {

    /**
     * Helper {@link ObjectOutputStream} that records calls to {@code flush()} and {@code reset()}
     * and can be configured to throw an {@link IOException} on {@code writeObject(Object)}.
     */
    private static class CountingObjectOutputStream extends ObjectOutputStream {

        int flushCount = 0;
        int resetCount = 0;
        boolean failOnWrite = false;

        CountingObjectOutputStream(OutputStream out) throws IOException {
            super(out);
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

        @Override
        public void writeObject(Object obj) throws IOException {
            if (failOnWrite) {
                throw new IOException("forced failure");
            }
            super.writeObject(obj);
        }
    }

    /**
     * Verify that {@link AutoFlushingObjectWriter#write(Object)} serialises the supplied
     * object, flushes the stream exactly once and does **not** reset the stream when the
     * reset frequency is not reached.
     */
    @Test
    public void testWriteSerialisesObjectAndFlushes() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        CountingObjectOutputStream cos = new CountingObjectOutputStream(baos);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(cos, 10); // high frequency → no reset

        String original = "hello‑world";
        writer.write(original);

        // --- verify the object was correctly written -------------------------------
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()));
        Object readBack = ois.readObject();
        assertEquals("The deserialized object must be equal to the original", original, readBack);

        // --- verify flush was invoked exactly once ---------------------------------
        assertEquals("flush() must be called once per write()", 1, cos.flushCount);

        // --- verify reset was not called -------------------------------------------
        assertEquals("reset() must not be called when frequency is not reached", 0, cos.resetCount);
    }

    /**
     * Verify that the writer resets the underlying {@link ObjectOutputStream}
     * after the configured number of writes.
     */
    @Test
    public void testResetOccursAtConfiguredFrequency() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        CountingObjectOutputStream cos = new CountingObjectOutputStream(baos);
        // reset after every 2 writes
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(cos, 2);

        writer.write("first");
        assertEquals("No reset after first write", 0, cos.resetCount);

        writer.write("second");
        assertEquals("Reset after second write (frequency = 2)", 1, cos.resetCount);

        writer.write("third");
        assertEquals("No reset after third write", 1, cos.resetCount);

        writer.write("fourth");
        assertEquals("Second reset after fourth write", 2, cos.resetCount);
    }

    /**
     * Edge case: a reset frequency of {@code 1} forces a reset after **every** write.
     */
    @Test
    public void testResetFrequencyOneResetsEveryWrite() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        CountingObjectOutputStream cos = new CountingObjectOutputStream(baos);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(cos, 1);

        writer.write("a");
        writer.write("b");
        writer.write("c");

        assertEquals("With frequency = 1, reset should be called for each write", 3, cos.resetCount);
    }

    /**
     * Edge case: a reset frequency of {@code 0} should also work (the implementation
     * resets on every write because {@code ++writeCounter >= 0} is always true).
     */
    @Test
    public void testResetFrequencyZeroResetsEveryWrite() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        CountingObjectOutputStream cos = new CountingObjectOutputStream(baos);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(cos, 0);

        writer.write("x");
        writer.write("y");

        assertEquals("With frequency = 0, reset should be called for each write", 2, cos.resetCount);
    }

    /**
     * Verify that an {@link IOException} thrown by the underlying stream propagates
     * out of {@link AutoFlushingObjectWriter#write(Object)}.
     */
    @Test
    public void testIOExceptionPropagation() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        CountingObjectOutputStream cos = new CountingObjectOutputStream(baos);
        cos.failOnWrite = true; // force writeObject to throw

        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(cos, 5);

        try {
            writer.write("will‑fail");
            fail("Expected IOException to be propagated");
        } catch (IOException e) {
            assertEquals("forced failure", e.getMessage());
        }

        // Even when the write fails, flush must not be called because the exception occurs
        // before the writer reaches the flush() line.
        assertEquals("flush() must not be called when writeObject fails", 0, cos.flushCount);
        // No reset should have been performed either.
        assertEquals("reset() must not be called when writeObject fails", 0, cos.resetCount);
    }
}
