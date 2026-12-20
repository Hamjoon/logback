package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.net.AutoFlushingObjectWriter;
import ch.qos.logback.core.net.ObjectWriterFactory;
import org.junit.Test;

import java.io.*;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ObjectWriterFactoryTest {

    /**
     * Verify that the factory returns a non‑null {@link AutoFlushingObjectWriter}
     * instance and that the returned type is exactly {@code AutoFlushingObjectWriter}.
     */
    @Test
    public void testFactoryCreatesAutoFlushingObjectWriter() throws IOException {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        assertNotNull("Factory should not return null", writer);
        assertTrue("Returned instance should be an AutoFlushingObjectWriter",
                writer instanceof AutoFlushingObjectWriter);
    }

    /**
     * The {@link ObjectOutputStream} writes a stream header (0xACED) when it is
     * constructed.  The factory creates the {@code ObjectOutputStream} internally,
     * therefore the header must be present immediately after the factory call.
     */
    @Test
    public void testStreamHeaderWrittenOnCreation() throws IOException {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Create the writer – this should cause the OOS header to be written.
        factory.newAutoFlushingObjectWriter(baos);

        byte[] bytes = baos.toByteArray();
        // ObjectOutputStream header is AC ED 00 05 (the first two bytes are AC ED)
        assertTrue("Stream should contain at least two bytes for the header",
                bytes.length >= 2);
        assertEquals((byte) 0xAC, bytes[0]);
        assertEquals((byte) 0xED, bytes[1]);
    }

    /**
     * Write a simple, serializable object (a {@link String}) through the writer
     * and then deserialize the bytes from the underlying stream to verify that
     * the writer really forwards data to the supplied {@link OutputStream}.
     */
    @Test
    public void testWriteObjectIsSerializedCorrectly() throws IOException, ClassNotFoundException {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);
        String original = "logback-test";

        writer.write(original);
        writer.flush(); // AutoFlushingObjectWriter flushes on write, but we call explicitly for safety.

        // Now read the object back using ObjectInputStream.
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            Object read = ois.readObject(); // first object read will be the String we wrote
            assertEquals("Deserialized object should match the original", original, read);
        }
    }

    /**
     * The factory forwards the {@code OOS_RESET_FREQUENCY} constant to the
     * {@link AutoFlushingObjectWriter}.  We inspect the private field
     * {@code resetFrequency} via reflection to ensure the value matches the
     * constant.
     */
    @Test
    public void testResetFrequencyIsPassedToWriter() throws Exception {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Use reflection to read the private field that stores the reset frequency.
        Field resetField = AutoFlushingObjectWriter.class.getDeclaredField("resetFrequency");
        resetField.setAccessible(true);
        int actualReset = (int) resetField.get(writer);

        assertEquals("Reset frequency should be the CoreConstants value",
                CoreConstants.OOS_RESET_FREQUENCY, actualReset);
    }

    /**
     * Passing a {@code null} {@link OutputStream} should result in a
     * {@link NullPointerException} (the {@code ObjectOutputStream} constructor
     * throws it).  The factory does not perform its own null‑check, therefore we
     * verify the expected exception.
     */
    @Test(expected = NullPointerException.class)
    public void testFactoryThrowsWhenOutputStreamIsNull() throws IOException {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        factory.newAutoFlushingObjectWriter(null);
    }
}
