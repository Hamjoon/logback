package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;

public class AutoFlushingObjectWriterTest {

    /**
     * A concrete {@link ObjectOutputStream} that records how many times {@code flush()}
     * and {@code reset()} have been invoked.  This allows us to verify the behaviour
     * of {@link AutoFlushingObjectWriter} without using any mocking framework.
     */
    private static class RecordingObjectOutputStream extends ObjectOutputStream {
        int flushCount = 0;
        int resetCount = 0;

        RecordingObjectOutputStream(OutputStream out) throws IOException {
            super(out);
        }

        @Override
        public void flush() throws IOException {
            super.flush();
            flushCount++;
        }

        @Override
        public void reset() throws IOException {
            super.reset();
            resetCount++;
        }
    }

    /**
     * Helper that creates a fresh {@link AutoFlushingObjectWriter} backed by a
     * {@link RecordingObjectOutputStream} and a {@link ByteArrayOutputStream}.
     *
     * @param resetFrequency the reset frequency to be used
     * @return a pair consisting of the writer and the underlying recording stream
     */
    private static class WriterBundle {
        final AutoFlushingObjectWriter writer;
        final RecordingObjectOutputStream recordingStream;
        final ByteArrayOutputStream rawBytes;

        WriterBundle(int resetFrequency) throws IOException {
            rawBytes = new ByteArrayOutputStream();
            recordingStream = new RecordingObjectOutputStream(rawBytes);
            writer = new AutoFlushingObjectWriter(recordingStream, resetFrequency);
        }
    }

    @Test
    public void testFlushIsInvokedAfterEachWrite() throws Exception {
        WriterBundle bundle = new WriterBundle(10); // high reset frequency – no reset expected
        String payload = "test-string";

        bundle.writer.write(payload);

        // verify that flush() has been called exactly once
        assertEquals("flush should be called once per write()", 1, bundle.recordingStream.flushCount);

        // deserialize the data to ensure the object was really written
        try (ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(bundle.rawBytes.toByteArray()))) {
            Object readBack = ois.readObject();
            assertEquals("deserialized object must equal original", payload, readBack);
        }
    }

    @Test
    public void testResetOccursAccordingToFrequency() throws Exception {
        final int resetFrequency = 3;
        WriterBundle bundle = new WriterBundle(resetFrequency);

        // write three objects – reset should happen after the third write
        bundle.writer.write("first");
        bundle.writer.write("second");
        bundle.writer.write("third");

        assertEquals("reset should have been called once after three writes",
                1, bundle.recordingStream.resetCount);
        assertEquals("flush should have been called three times",
                3, bundle.recordingStream.flushCount);

        // write three more objects – second reset
        bundle.writer.write("fourth");
        bundle.writer.write("fifth");
        bundle.writer.write("sixth");

        assertEquals("reset should have been called twice after six writes",
                2, bundle.recordingStream.resetCount);
        assertEquals("flush should have been called six times",
                6, bundle.recordingStream.flushCount);
    }

    @Test
    public void testResetFrequencyOfOneResetsEveryWrite() throws Exception {
        WriterBundle bundle = new WriterBundle(1); // reset after each write

        bundle.writer.write("a");
        bundle.writer.write("b");

        assertEquals("reset should be called for every write when frequency is 1",
                2, bundle.recordingStream.resetCount);
        assertEquals("flush should also be called for every write",
                2, bundle.recordingStream.flushCount);
    }

    @Test
    public void testWriteNullObjectIsHandled() throws Exception {
        WriterBundle bundle = new WriterBundle(5);
        bundle.writer.write(null);

        assertEquals("flush must be called even for null payload", 1, bundle.recordingStream.flushCount);
        assertEquals("reset must not be triggered yet", 0, bundle.recordingStream.resetCount);

        // deserialize and verify we get a null back
        try (ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(bundle.rawBytes.toByteArray()))) {
            Object readBack = ois.readObject();
            assertNull("deserialized value should be null", readBack);
        }
    }

    @Test
    public void testMultipleObjectTypesPreserveOrder() throws Exception {
        WriterBundle bundle = new WriterBundle(10);
        String str = "hello";
        Integer num = 42;
        Double dbl = 3.14;

        bundle.writer.write(str);
        bundle.writer.write(num);
        bundle.writer.write(dbl);

        assertEquals("three flushes expected", 3, bundle.recordingStream.flushCount);
        assertEquals("no reset expected", 0, bundle.recordingStream.resetCount);

        // read back in the same order
        try (ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(bundle.rawBytes.toByteArray()))) {
            assertEquals(str, ois.readObject());
            assertEquals(num, ois.readObject());
            assertEquals(dbl, ois.readObject());
        }
    }
}
