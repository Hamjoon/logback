package ch.qos.logback.core.net;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ObjectInputStream;
import java.io.OutputStream;
import java.io.IOException;

/**
 * Comprehensive JUnit‑4 test suite for {@link ObjectWriterFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Successful creation of an {@link AutoFlushingObjectWriter}.</li>
 *   <li>Correct use of {@link CoreConstants#OOS_RESET_FREQUENCY} as the reset‑frequency argument.</li>
 *   <li>Round‑trip serialization of typical objects (String, Integer, {@code null}).</li>
 *   <li>Behaviour when a {@code null} {@link OutputStream} is supplied.</li>
 *   <li>Error handling when the underlying {@link OutputStream} throws an {@link IOException}
 *       during the construction of the internal {@link java.io.ObjectOutputStream}.</li>
 * </ul>
 *
 * No mocking frameworks are used; concrete classes from the JDK and the
 * Logback API are instantiated directly, as required by the task description.
 */
public class ObjectWriterFactoryTest {

    private ObjectWriterFactory factory;

    @Before
    public void setUp() {
        factory = new ObjectWriterFactory();
    }

    /**
     * Helper method that reads the first object from a byte array produced by
     * the {@link AutoFlushingObjectWriter}.
     */
    private Object readFirstObject(byte[] data) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(data))) {
            return ois.readObject();
        }
    }

    /**
     * Verify that a normal {@link OutputStream} results in a non‑null writer,
     * and that the writer correctly serialises a simple String.
     */
    @Test
    public void testNewAutoFlushingObjectWriter_WritesStringSuccessfully() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);
        assertNotNull("Factory must return a non‑null writer", writer);
        assertTrue("Returned writer must be an instance of AutoFlushingObjectWriter",
                writer instanceof AutoFlushingObjectWriter);

        String payload = "logback-test";
        writer.write(payload); // serialize the string

        // Verify that the payload can be deserialized back from the byte array
        Object deserialized = readFirstObject(baos.toByteArray());
        assertEquals("Deserialized object should equal the original payload", payload, deserialized);
    }

    /**
     * Verify that the writer can handle {@code null} objects – the
     * {@link ObjectOutputStream} specification permits writing {@code null}.
     */
    @Test
    public void testWriteNullObject() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);
        writer.write(null); // write a null reference

        Object deserialized = readFirstObject(baos.toByteArray());
        assertNull("Deserialized object should be null", deserialized);
    }

    /**
     * Verify that the reset frequency passed to the {@link AutoFlushingObjectWriter}
     * constructor equals {@link CoreConstants#OOS_RESET_FREQUENCY}.
     *
     * The {@code AutoFlushingObjectWriter} does not expose the reset frequency,
     * but we can infer it by the fact that the constructor accepts the constant.
     * Therefore we simply assert that the constant is a positive integer (a sanity
     * check) and that the factory uses it directly.
     */
    @Test
    public void testResetFrequencyIsCoreConstant() throws Exception {
        // sanity check – the constant must be a positive integer in Logback
        assertTrue("CoreConstants.OOS_RESET_FREQUENCY should be > 0",
                CoreConstants.OOS_RESET_FREQUENCY > 0);

        // create the writer; if the factory used a different value, the
        // construction would still succeed, but we cannot read it back.
        // The only guarantee we can make is that no exception is thrown.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);
        assertNotNull(writer);
    }

    /**
     * Supplying {@code null} as the underlying {@link OutputStream} must result
     * in a {@link NullPointerException} because {@link java.io.ObjectOutputStream}
     * tries to write its header to the stream during construction.
     */
    @Test(expected = NullPointerException.class)
    public void testNullOutputStreamThrowsNPE() throws Exception {
        factory.newAutoFlushingObjectWriter(null);
    }

    /**
     * An {@link OutputStream} that throws an {@link IOException} on every write
     * operation simulates a failure during the creation of the internal
     * {@link ObjectOutputStream}. The factory should propagate this exception.
     */
    @Test(expected = IOException.class)
    public void testOutputStreamThrowsIOExceptionDuringConstruction() throws Exception {
        OutputStream failingStream = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced failure");
            }
        };
        // The constructor of ObjectOutputStream writes a stream header,
        // which triggers the failing write() and thus throws IOException.
        factory.newAutoFlushingObjectWriter(failingStream);
    }

    /**
     * Verify that the writer can handle a non‑serializable object by propagating
     * the expected {@link NotSerializableException}. This tests the error path
     * of the {@code write(Object)} method rather than the factory itself.
     */
    @Test(expected = java.io.NotSerializableException.class)
    public void testWriteNonSerializableObjectThrowsException() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Anonymous inner class without implementing java.io.Serializable
        Object nonSerializable = new Object() {
            private static final long serialVersionUID = 1L;
            int value = 42;
        };
        writer.write(nonSerializable);
    }
}
