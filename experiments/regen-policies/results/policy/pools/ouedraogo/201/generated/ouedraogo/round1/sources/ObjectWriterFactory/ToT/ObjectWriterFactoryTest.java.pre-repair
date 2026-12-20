package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.io.*;

import static org.junit.Assert.*;

public class ObjectWriterFactoryTest {

    /**
     * Typical use case: a valid OutputStream is supplied.
     * The factory should return a non‑null AutoFlushingObjectWriter,
     * the writer should correctly serialize objects, and the underlying
     * ObjectOutputStream must be built on the supplied stream.
     */
    @Test
    public void testNewAutoFlushingObjectWriterCreatesWriterAndWritesObject() throws Exception {
        // arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();

        // act
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // assert – writer is created
        assertNotNull("Factory must return a writer", writer);
        assertTrue("Writer must implement ObjectWriter", writer instanceof ObjectWriter);

        // write an object and read it back to verify correct wiring
        String original = "logback-test-string";
        writer.write(original);
        writer.write(null); // also test that null can be written

        // read the objects back
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        Object read1 = ois.readObject();
        Object read2 = ois.readObject();

        assertEquals("Written object must be read back unchanged", original, read1);
        assertNull("Written null must be read back as null", read2);
    }

    /**
     * Edge case: verify that the reset frequency passed to the
     * AutoFlushingObjectWriter constructor matches the constant
     * {@code CoreConstants.OOS_RESET_FREQUENCY}.
     * This is done via reflection because the field is private.
     */
    @Test
    public void testResetFrequencyIsSetToCoreConstant() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();

        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // The AutoFlushingObjectWriter stores the reset frequency in a private int field.
        // The exact name is not part of the public API, but in the reference implementation
        // it is called "resetFrequency". We attempt to read it; if the name changes the test
        // will fail, which is acceptable because the contract (use of the constant) would be broken.
        java.lang.reflect.Field resetField = null;
        Class<?> cls = writer.getClass();
        while (cls != null) {
            try {
                resetField = cls.getDeclaredField("resetFrequency");
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        assertNotNull("AutoFlushingObjectWriter should have a field named resetFrequency", resetField);
        resetField.setAccessible(true);
        int actualReset = resetField.getInt(writer);
        assertEquals("Reset frequency must equal CoreConstants.OOS_RESET_FREQUENCY",
                CoreConstants.OOS_RESET_FREQUENCY, actualReset);
    }

    /**
     * Error scenario: passing {@code null} as the OutputStream should result
     * in a {@link NullPointerException} (thrown by {@link ObjectOutputStream}
     * constructor). The factory does not catch it.
     */
    @Test(expected = NullPointerException.class)
    public void testFactoryThrowsWhenOutputStreamIsNull() throws Exception {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        factory.newAutoFlushingObjectWriter(null);
    }

    /**
     * Error scenario: the underlying OutputStream throws an {@link IOException}
     * during write. The writer must propagate this exception.
     */
    @Test
    public void testWritePropagatesIOExceptionFromUnderlyingStream() throws Exception {
        // arrange – a stream that fails on write
        OutputStream failingStream = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced failure");
            }
        };
        ObjectWriterFactory factory = new ObjectWriterFactory();
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(failingStream);

        // act & assert
        try {
            writer.write("any");
            fail("Expected IOException to be propagated from underlying stream");
        } catch (IOException e) {
            assertEquals("forced failure", e.getMessage());
        }
    }
}
