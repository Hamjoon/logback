package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * JUnit4 test suite for {@link AutoFlushingObjectWriter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic write functionality (object is serialized and flushed).</li>
 *   <li>Handling of {@code null} objects.</li>
 *   <li>Automatic reset after the configured {@code resetFrequency}.</li>
 *   <li>Behaviour when {@code resetFrequency} is zero.</li>
 *   <li>Propagation of {@link IOException} from the underlying stream.</li>
 * </ul>
 */
public class AutoFlushingObjectWriterTest {

    /** Helper to deserialize the content of a ByteArrayOutputStream. */
    private Object deserialize(ByteArrayOutputStream baos) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            return ois.readObject();
        }
    }

    /** --------------------------------------------------------------------- *
     *  Public method list (extracted from the source)
     *  --------------------------------------------------------------------- *
     *  1. AutoFlushingObjectWriter(ObjectOutputStream objectOutputStream, int resetFrequency)
     *  2. void write(Object object) throws IOException
     *  --------------------------------------------------------------------- */

    /** --------------------------------------------------------------------- *
     *  1. Basic write – object is correctly serialized and flushed.
     *  --------------------------------------------------------------------- */
    @Test
    public void testWriteSerializesObject() throws IOException, ClassNotFoundException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(oos, 10);

        String payload = "test-string";
        writer.write(payload);

        // The stream must contain data after the write (flush guarantees this)
        assertTrue("Underlying stream should contain data after write", baos.size() > 0);

        // Deserialize and verify the object
        Object deserialized = deserialize(baos);
        assertEquals("Deserialized object must equal original", payload, deserialized);
    }

    /** --------------------------------------------------------------------- *
     *  2. Write of a null object – should serialize a null reference.
     *  --------------------------------------------------------------------- */
    @Test
    public void testWriteNullObject() throws IOException, ClassNotFoundException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(oos, 5);

        writer.write(null);

        Object deserialized = deserialize(baos);
        assertNull("Deserialized object should be null", deserialized);
    }

    /** --------------------------------------------------------------------- *
     *  3. Reset occurs after the configured resetFrequency.
     *  --------------------------------------------------------------------- */
    private static class ResetCountingObjectOutputStream extends ObjectOutputStream {
        private final AtomicInteger resetCount = new AtomicInteger(0);

        ResetCountingObjectOutputStream(OutputStream out) throws IOException {
            super(out);
        }

        @Override
        public void reset() throws IOException {
            super.reset();
            resetCount.incrementAndGet();
        }

        int getResetCount() {
            return resetCount.get();
        }
    }

    @Test
    public void testResetOccursAfterFrequency() throws IOException, ClassNotFoundException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ResetCountingObjectOutputStream oos = new ResetCountingObjectOutputStream(baos);
        int frequency = 2;
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(oos, frequency);

        writer.write("first");
        assertEquals("Reset should not have been called yet", 0, oos.getResetCount());

        writer.write("second");
        assertEquals("Reset should be called once after reaching frequency", 1, oos.getResetCount());

        // A third write should start a new counter period
        writer.write("third");
        assertEquals("Reset should still be 1 (third write not yet reached frequency)", 1, oos.getResetCount());

        writer.write("fourth");
        assertEquals("Reset should be called a second time after the next period", 2, oos.getResetCount());
    }

    /** --------------------------------------------------------------------- *
     *  4. resetFrequency == 0 – reset is performed on every write.
     *  --------------------------------------------------------------------- */
    @Test
    public void testZeroResetFrequency() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ResetCountingObjectOutputStream oos = new ResetCountingObjectOutputStream(baos);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(oos, 0);

        writer.write("a");
        assertEquals("With frequency 0 reset should be called on first write", 1, oos.getResetCount());

        writer.write("b");
        assertEquals("With frequency 0 reset should be called on each write", 2, oos.getResetCount());
    }

    /** --------------------------------------------------------------------- *
     *  5. IOException propagated from writeObject().
     *  --------------------------------------------------------------------- */
    private static class FailingWriteObjectOutputStream extends ObjectOutputStream {
        FailingWriteObjectOutputStream(OutputStream out) throws IOException {
            super(out);
        }

        @Override
        protected void writeObjectOverride(Object obj) throws IOException {
            throw new IOException("Simulated writeObject failure");
        }

        // ObjectOutputStream delegates to writeObjectOverride via writeObject(Object)
        // but the public writeObject method is final, so we must override a protected
        // method that it eventually calls. The easiest way is to override writeObject
        // itself via reflection, but for the purpose of this test we can simply
        // override writeObject(Object) by providing a subclass that throws in writeObject.
        @Override
        public void writeObject(Object obj) throws IOException {
            throw new IOException("Simulated writeObject failure");
        }
    }

    @Test(expected = IOException.class)
    public void testWritePropagatesIOExceptionFromWriteObject() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        FailingWriteObjectOutputStream failingOos = new FailingWriteObjectOutputStream(baos);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(failingOos, 5);
        writer.write("will-fail");
    }

    /** --------------------------------------------------------------------- *
     *  6. IOException propagated from flush().
     *  --------------------------------------------------------------------- */
    private static class FailingFlushObjectOutputStream extends ObjectOutputStream {
        FailingFlushObjectOutputStream(OutputStream out) throws IOException {
            super(out);
        }

        @Override
        public void flush() throws IOException {
            throw new IOException("Simulated flush failure");
        }
    }

    @Test(expected = IOException.class)
    public void testWritePropagatesIOExceptionFromFlush() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        FailingFlushObjectOutputStream failingOos = new FailingFlushObjectOutputStream(baos);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(failingOos, 5);
        writer.write("will-fail-flush");
    }

    /** --------------------------------------------------------------------- *
     *  7. Verify that writeCounter resets after a reset.
     *  --------------------------------------------------------------------- */
    @Test
    public void testWriteCounterResetsAfterReset() throws IOException {
        // Use the ResetCountingObjectOutputStream to observe resets.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ResetCountingObjectOutputStream oos = new ResetCountingObjectOutputStream(baos);
        int frequency = 3;
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(oos, frequency);

        // Perform three writes – this should trigger a reset
        writer.write("1");
        writer.write("2");
        writer.write("3");
        assertEquals("Reset should have been called once after three writes", 1, oos.getResetCount());

        // Next three writes should trigger a second reset
        writer.write("4");
        writer.write("5");
        writer.write("6");
        assertEquals("Reset should have been called twice after six writes", 2, oos.getResetCount());
    }
}
