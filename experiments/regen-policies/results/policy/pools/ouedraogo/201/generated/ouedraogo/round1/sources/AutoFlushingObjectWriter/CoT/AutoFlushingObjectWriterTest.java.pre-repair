package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AutoFlushingObjectWriter;
import ch.qos.logback.core.net.ObjectWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Test suite for {@link AutoFlushingObjectWriter}.
 *
 * Public API extracted:
 * <ul>
 *   <li>public AutoFlushingObjectWriter(ObjectOutputStream objectOutputStream, int resetFrequency)</li>
 *   <li>public void write(Object object) throws IOException</li>
 * </ul>
 *
 * The tests cover:
 * <ul>
 *   <li>basic write/flush behavior</li>
 *   <li>reset logic according to {@code resetFrequency}</li>
 *   <li>edge cases for {@code resetFrequency} values (0, negative, 1)</li>
 *   <li>writing {@code null}</li>
 *   <li>propagation of {@link IOException}</li>
 * </ul>
 */
public class AutoFlushingObjectWriterTest {

    /**
     * Helper ObjectOutputStream that records calls to {@code flush()} and {@code reset()}.
     */
    private static class TrackingObjectOutputStream extends ObjectOutputStream {
        private int flushCount = 0;
        private int resetCount = 0;

        TrackingObjectOutputStream(ByteArrayOutputStream out) throws IOException {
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

        int getFlushCount() {
            return flushCount;
        }

        int getResetCount() {
            return resetCount;
        }
    }

    /**
     * Helper ObjectOutputStream that deliberately throws an IOException when
     * {@code writeObject} is invoked. Used to verify exception propagation.
     */
    private static class FailingObjectOutputStream extends ObjectOutputStream {
        FailingObjectOutputStream() throws IOException {
            super(new ByteArrayOutputStream()); // underlying stream is irrelevant
        }

        @Override
        public void writeObject(Object obj) throws IOException {
            throw new IOException("forced failure");
        }
    }

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testWriteFlushesAndWritesObject() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TrackingObjectOutputStream tos = new TrackingObjectOutputStream(baos);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(tos, 10);

        String payload = "hello world";
        writer.write(payload);

        // Verify that flush was invoked at least once
        assertThat("flush should have been called", tos.getFlushCount(), greaterThanOrEqualTo(1));

        // Verify that the object was actually written and can be read back
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()));
        Object readBack = ois.readObject();
        assertEquals("object read back must equal the written one", payload, readBack);

        // No reset should have happened because resetFrequency = 10
        assertEquals("reset should not have been called", 0, tos.getResetCount());
    }

    @Test
    public void testWriteNullObject() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TrackingObjectOutputStream tos = new TrackingObjectOutputStream(baos);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(tos, 5);

        writer.write(null);

        // Verify flush
        assertThat(tos.getFlushCount(), greaterThanOrEqualTo(1));

        // Verify that a null can be read back
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()));
        Object readBack = ois.readObject();
        assertNull("null object should be deserialized as null", readBack);
    }

    // -------------------------------------------------------------------------
    // Reset frequency tests
    // -------------------------------------------------------------------------

    @Test
    public void testResetIsTriggeredAfterExactFrequency() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TrackingObjectOutputStream tos = new TrackingObjectOutputStream(baos);
        int resetFreq = 2;
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(tos, resetFreq);

        writer.write("first");
        assertEquals("reset should not have been called after 1st write", 0, tos.getResetCount());

        writer.write("second");
        assertEquals("reset should be called after 2nd write", 1, tos.getResetCount());

        // After reset, counter is cleared; third write should not trigger reset yet
        writer.write("third");
        assertEquals("reset count should remain 1 after 3rd write", 1, tos.getResetCount());

        writer.write("fourth");
        assertEquals("reset should be called again after 4th write", 2, tos.getResetCount());
    }

    @Test
    public void testResetFrequencyOneTriggersResetEveryWrite() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TrackingObjectOutputStream tos = new TrackingObjectOutputStream(baos);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(tos, 1);

        writer.write("a");
        writer.write("b");
        writer.write("c");

        assertEquals("reset should have been called three times", 3, tos.getResetCount());
    }

    @Test
    public void testResetFrequencyZeroTreatsAsEveryWrite() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TrackingObjectOutputStream tos = new TrackingObjectOutputStream(baos);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(tos, 0);

        writer.write("x");
        writer.write("y");

        // Because writeCounter starts at 0, ++writeCounter >= 0 is true on each write
        assertEquals("reset should be called on each write when resetFrequency is 0", 2, tos.getResetCount());
    }

    @Test
    public void testNegativeResetFrequencyActsLikeZero() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TrackingObjectOutputStream tos = new TrackingObjectOutputStream(baos);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(tos, -3);

        writer.write("one");
        writer.write("two");
        writer.write("three");

        // Each write should trigger reset because the condition (writeCounter >= negative) is always true
        assertEquals("reset should be called on each write when resetFrequency is negative", 3, tos.getResetCount());
    }

    // -------------------------------------------------------------------------
    // Exception handling tests
    // -------------------------------------------------------------------------

    @Test(expected = IOException.class)
    public void testWritePropagatesIOException() throws Exception {
        FailingObjectOutputStream failingStream = new FailingObjectOutputStream();
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(failingStream, 5);

        // This call must throw the IOException we forced in FailingObjectOutputStream
        writer.write("will fail");
    }
}
