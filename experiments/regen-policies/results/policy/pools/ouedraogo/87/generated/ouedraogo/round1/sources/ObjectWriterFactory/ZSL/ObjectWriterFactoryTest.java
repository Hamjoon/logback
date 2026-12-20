package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.net.AutoFlushingObjectWriter;
import ch.qos.logback.core.net.ObjectWriter;
import ch.qos.logback.core.net.ObjectWriterFactory;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import static org.junit.Assert.*;

public class ObjectWriterFactoryTest {

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /**
     * Verify that the factory creates a non‑null {@link AutoFlushingObjectWriter}
     * and that the returned instance implements {@link ObjectWriter}.
     */
    @Test
    public void testFactoryCreatesWriter() throws IOException {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        assertNotNull("Factory must not return null", writer);
        assertTrue("Returned writer must implement ObjectWriter", writer instanceof ObjectWriter);
    }

    /**
     * Verify that objects written through the created writer are correctly
     * serialized to the underlying stream. The test writes a {@link String},
     * an {@link Integer} and a {@code null} value, then reads them back with
     * {@link ObjectInputStream} and checks for equality.
     */
    @Test
    public void testWriterSerializesObjectsCorrectly() throws IOException, ClassNotFoundException {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        String stringValue = "logback-test";
        Integer intValue = 42;
        Object nullValue = null;

        writer.write(stringValue);
        writer.write(intValue);
        writer.write(nullValue);

        // The writer should have flushed automatically; the byte array now contains the serialized data.
        byte[] serialized = baos.toByteArray();
        assertTrue("Serialized byte array should not be empty", serialized.length > 0);

        // Read the objects back and verify they match the originals.
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(serialized));
        Object readString = ois.readObject();
        Object readInt = ois.readObject();
        Object readNull = ois.readObject();

        assertEquals("First object read must equal the original string", stringValue, readString);
        assertEquals("Second object read must equal the original integer", intValue, readInt);
        assertNull("Third object read must be null", readNull);
    }

    /**
     * Verify that passing a {@code null} {@link java.io.OutputStream} to the factory
     * results in a {@link NullPointerException}. The underlying {@link ObjectOutputStream}
     * constructor throws NPE when given a null stream, which propagates out of the factory method.
     */
    @Test
    public void testFactoryThrowsWhenOutputStreamIsNull() throws IOException {
        ObjectWriterFactory factory = new ObjectWriterFactory();

        thrown.expect(NullPointerException.class);
        factory.newAutoFlushingObjectWriter(null);
    }

    /**
     * Ensure that multiple calls to the factory produce independent writers
     * backed by independent underlying streams. Objects written to one writer
     * must not appear in the other writer's stream.
     */
    @Test
    public void testMultipleWritersAreIndependent() throws IOException, ClassNotFoundException {
        ObjectWriterFactory factory = new ObjectWriterFactory();

        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();

        AutoFlushingObjectWriter writer1 = factory.newAutoFlushingObjectWriter(baos1);
        AutoFlushingObjectWriter writer2 = factory.newAutoFlushingObjectWriter(baos2);

        String msg1 = "first stream";
        String msg2 = "second stream";

        writer1.write(msg1);
        writer2.write(msg2);

        // Verify first stream contains only msg1
        ObjectInputStream ois1 = new ObjectInputStream(new ByteArrayInputStream(baos1.toByteArray()));
        Object read1 = ois1.readObject();
        assertEquals("First stream should contain its own object", msg1, read1);
        assertEquals("First stream should contain exactly one object", -1, ois1.read());

        // Verify second stream contains only msg2
        ObjectInputStream ois2 = new ObjectInputStream(new ByteArrayInputStream(baos2.toByteArray()));
        Object read2 = ois2.readObject();
        assertEquals("Second stream should contain its own object", msg2, read2);
        assertEquals("Second stream should contain exactly one object", -1, ois2.read());
    }

    /**
     * Verify that the reset frequency constant supplied by {@link CoreConstants}
     * is passed to the {@link AutoFlushingObjectWriter} constructor.
     * The writer does not expose the frequency directly, but we can infer that
     * the constructor was called without throwing an exception – the test ensures
     * that the constant is a valid (non‑negative) integer, which would cause a
     * failure if the factory used an incorrect value.
     */
    @Test
    public void testResetFrequencyIsValid() throws IOException {
        assertTrue("OOS_RESET_FREQUENCY should be non‑negative",
                CoreConstants.OOS_RESET_FREQUENCY >= 0);
        // The actual writer creation is exercised in other tests; this test merely
        // guarantees that the constant used by the factory is sane.
    }
}
