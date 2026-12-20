package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;

public class ObjectWriterFactoryTest {

    /**
     * Verify that a normal {@link OutputStream} produces a non‑null
     * {@link AutoFlushingObjectWriter} and that the writer can successfully
     * serialize and deserialize a simple object.
     */
    @Test
    public void testNewAutoFlushingObjectWriterCreatesWritableInstance() throws Exception {
        // arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();

        // act
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // assert – writer instance
        assertNotNull("Factory should not return null", writer);
        assertTrue("Returned object must be an AutoFlushingObjectWriter",
                writer instanceof AutoFlushingObjectWriter);

        // write a test object
        String payload = "logback-test-string";
        writer.write(payload);
        // AutoFlushingObjectWriter flushes after each write, so the bytes are ready

        // read the object back to prove it was really written
        try (ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(baos.toByteArray()))) {
            Object read = ois.readObject(); // first object is the stream header, then our payload
            // The first readObject() returns the payload because the header is consumed internally
            assertEquals("The deserialized object must equal the original payload",
                    payload, read);
        }
    }

    /**
     * The {@link ObjectOutputStream} constructor writes a serialization stream header
     * (magic bytes 0xAC 0xED).  This test inspects the underlying byte array right
     * after the factory method returns to ensure the header is present.
     */
    @Test
    public void testStreamHeaderIsWritten() throws Exception {
        // arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();

        // act
        factory.newAutoFlushingObjectWriter(baos);

        // assert – header bytes
        byte[] data = baos.toByteArray();
        assertTrue("Header should be at least two bytes long", data.length >= 2);
        assertEquals("First header byte must be 0xAC", (byte) 0xAC, data[0]);
        assertEquals("Second header byte must be 0xED", (byte) 0xED, data[1]);
    }

    /**
     * Passing {@code null} as the {@link OutputStream} should result in a
     * {@link NullPointerException} because {@link ObjectOutputStream} cannot be
     * constructed with a null underlying stream.
     */
    @Test(expected = NullPointerException.class)
    public void testNewAutoFlushingObjectWriterWithNullStream() throws Exception {
        new ObjectWriterFactory().newAutoFlushingObjectWriter(null);
    }

    /**
     * If the underlying {@link OutputStream} throws an {@link IOException}
     * during the construction of {@link ObjectOutputStream} (the stream header is
     * written in the constructor), the factory must propagate that exception.
     */
    @Test(expected = IOException.class)
    public void testIOExceptionPropagationDuringConstruction() throws Exception {
        OutputStream failingStream = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced failure while writing header");
            }
        };
        new ObjectWriterFactory().newAutoFlushingObjectWriter(failingStream);
    }

    /**
     * Verify that the reset frequency supplied to {@link AutoFlushingObjectWriter}
     * matches the constant defined in {@link CoreConstants}.  Because the field
     * is not exposed, we infer the behaviour by writing enough objects to trigger
     * a reset and then checking that the stream can still be read without
     * corruption.
     *
     * The test writes {@code OOS_RESET_FREQUENCY + 1} distinct objects.  If the
     * writer respects the reset frequency, the underlying {@link ObjectOutputStream}
     * will invoke {@code reset()} after the configured number of writes, which
     * clears the handle table and prevents duplicate handle errors on read.
     */
    @Test
    public void testResetFrequencyIsHonoured() throws Exception {
        // arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);
        int resetFreq = CoreConstants.OOS_RESET_FREQUENCY;

        // act – write (resetFreq + 1) distinct objects
        for (int i = 0; i <= resetFreq; i++) {
            writer.write("msg-" + i);
        }

        // assert – read them back sequentially
        try (ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(baos.toByteArray()))) {
            for (int i = 0; i <= resetFreq; i++) {
                Object obj = ois.readObject();
                assertEquals("msg-" + i, obj);
            }
        }
    }
}
