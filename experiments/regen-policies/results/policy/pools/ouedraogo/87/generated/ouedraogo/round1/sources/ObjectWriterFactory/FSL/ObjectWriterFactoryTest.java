package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.net.AutoFlushingObjectWriter;
import ch.qos.logback.core.net.ObjectWriterFactory;
import org.junit.Test;

import java.io.*;

import static org.junit.Assert.*;

public class ObjectWriterFactoryTest {

    /**
     * Verify that the factory creates a non‑null {@link AutoFlushingObjectWriter},
     * that the writer can serialise an object and the resulting byte stream can be
     * deserialised back to the original value.
     */
    @Test
    public void testNewAutoFlushingObjectWriterCreatesWritableInstance() throws Exception {
        // arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();

        // act
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // assert – writer is created
        assertNotNull("Factory must not return null", writer);
        assertTrue("Writer must be an instance of AutoFlushingObjectWriter",
                writer instanceof AutoFlushingObjectWriter);

        // write a simple object
        String payload = "test‑payload";
        writer.write(payload);
        // AutoFlushingObjectWriter flushes after each write, so the data is already in baos

        // read back using ObjectInputStream
        try (ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(baos.toByteArray()))) {
            Object read = ois.readObject();
            assertEquals("Deserialized object must equal the original payload", payload, read);
        }
    }

    /**
     * The {@link AutoFlushingObjectWriter} constructor receives the reset frequency
     * from {@link CoreConstants#OOS_RESET_FREQUENCY}.  This test uses reflection to
     * verify that the value stored inside the writer matches the constant.
     */
    @Test
    public void testWriterUsesCorrectResetFrequency() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();

        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);
        assertNotNull(writer);

        // The field in AutoFlushingObjectWriter that holds the frequency is named
        // "resetFrequency" (as per the official Logback source).  Access it reflectively.
        java.lang.reflect.Field freqField = AutoFlushingObjectWriter.class.getDeclaredField("resetFrequency");
        freqField.setAccessible(true);
        int actualFrequency = (int) freqField.get(writer);

        assertEquals("Reset frequency must be the constant defined in CoreConstants",
                CoreConstants.OOS_RESET_FREQUENCY, actualFrequency);
    }

    /**
     * Write enough objects to exceed the reset frequency and ensure that no
     * unexpected exception is thrown.  The writer should continue to serialize
     * objects correctly after the reset point.
     */
    @Test
    public void testWriteBeyondResetFrequencyDoesNotFail() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();

        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);
        int resetFreq = CoreConstants.OOS_RESET_FREQUENCY;

        // Write (resetFreq + 2) distinct objects.
        for (int i = 0; i < resetFreq + 2; i++) {
            writer.write("msg-" + i);
        }

        // Verify that all objects can be read back in order.
        try (ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(baos.toByteArray()))) {
            for (int i = 0; i < resetFreq + 2; i++) {
                Object obj = ois.readObject();
                assertEquals("msg-" + i, obj);
            }
        }
    }

    /**
     * The factory should propagate an {@link IOException} that occurs while the
     * underlying {@link ObjectOutputStream} writes its stream header.  This is
     * simulated by an {@link OutputStream} that always throws {@code IOException}
     * on any write operation.
     */
    @Test(expected = IOException.class)
    public void testFactoryPropagatesIOExceptionFromFailingOutputStream() throws Exception {
        OutputStream failing = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced failure");
            }

            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                throw new IOException("forced failure");
            }
        };
        ObjectWriterFactory factory = new ObjectWriterFactory();
        // This call should throw IOException because the stream header cannot be written.
        factory.newAutoFlushingObjectWriter(failing);
    }

    /**
     * Passing {@code null} as the {@link OutputStream} should result in a
     * {@link NullPointerException} (thrown by {@link ObjectOutputStream}'s constructor).
     */
    @Test(expected = NullPointerException.class)
    public void testFactoryThrowsWhenOutputStreamIsNull() throws Exception {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        factory.newAutoFlushingObjectWriter(null);
    }
}
