package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.net.AutoFlushingObjectWriter;
import ch.qos.logback.core.net.ObjectWriterFactory;
import org.junit.Test;

import java.io.*;

import static org.junit.Assert.*;

public class ObjectWriterFactoryTest {

    /**
     * Public method extracted from {@link ObjectWriterFactory}.
     *
     * <pre>
     * public AutoFlushingObjectWriter newAutoFlushingObjectWriter(OutputStream outputStream) throws IOException
     * </pre>
     */

    // -------------------------------------------------------------------------
    // Basic happy‑path test
    // -------------------------------------------------------------------------
    @Test
    public void testNewAutoFlushingObjectWriterCreatesInstance() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();

        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        assertNotNull("Factory should return a non‑null writer", writer);
        assertTrue("Returned instance must be an AutoFlushingObjectWriter",
                writer instanceof AutoFlushingObjectWriter);
    }

    // -------------------------------------------------------------------------
    // Verify that the writer can actually write a serializable object
    // -------------------------------------------------------------------------
    @Test
    public void testWriterCanWriteObject() throws IOException, ClassNotFoundException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        String payload = "logback-test";
        writer.write(payload);
        writer.flush(); // AutoFlushingObjectWriter flushes after each write, but explicit call is safe

        // The stream now contains a Java serialization of the string.
        // Let's deserialize it to be sure the write succeeded.
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            Object read = ois.readObject(); // first object is the payload we wrote
            assertEquals("Deserialized object must equal the original payload", payload, read);
        }
    }

    // -------------------------------------------------------------------------
    // Writing a null object should be allowed (ObjectOutputStream writes a TC_NULL)
    // -------------------------------------------------------------------------
    @Test
    public void testWriterCanWriteNull() throws IOException, ClassNotFoundException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        writer.write(null);
        writer.flush();

        // Verify that the stream contains something (header + null marker)
        assertTrue("Stream should contain data after writing null", baos.size() > 0);

        // Deserialization should yield a null reference
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            Object read = ois.readObject();
            assertNull("Deserialized object must be null", read);
        }
    }

    // -------------------------------------------------------------------------
    // Edge case: passing a null OutputStream – the factory should throw NPE
    // -------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testFactoryThrowsNPEWhenOutputStreamIsNull() throws IOException {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        factory.newAutoFlushingObjectWriter(null);
    }

    // -------------------------------------------------------------------------
    // Edge case: underlying OutputStream throws during the header write.
    // ObjectOutputStream writes its header in the constructor, so the factory
    // must propagate the IOException.
    // -------------------------------------------------------------------------
    @Test(expected = IOException.class)
    public void testFactoryPropagatesIOExceptionFromHeaderWrite() throws IOException {
        OutputStream alwaysFail = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced failure on header write");
            }
        };
        ObjectWriterFactory factory = new ObjectWriterFactory();
        factory.newAutoFlushingObjectWriter(alwaysFail);
    }

    // -------------------------------------------------------------------------
    // Edge case: writer.write() must propagate IOException coming from the
    // underlying OutputStream after the header has been successfully written.
    // -------------------------------------------------------------------------
    @Test(expected = IOException.class)
    public void testWriterWritePropagatesIOExceptionFromUnderlyingStream() throws IOException {
        // Allow the first few bytes (header) to be written, then fail.
        OutputStream flaky = new OutputStream() {
            private int written = 0;
            private static final int ALLOWED_HEADER_BYTES = 10; // enough for OOS header

            @Override
            public void write(int b) throws IOException {
                if (written++ < ALLOWED_HEADER_BYTES) {
                    // swallow header bytes
                } else {
                    throw new IOException("forced failure on write after header");
                }
            }
        };

        ObjectWriterFactory factory = new ObjectWriterFactory();
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(flaky);

        // This call should trigger the IOException defined above
        writer.write("any object");
    }

    // -------------------------------------------------------------------------
    // Verify that the reset frequency passed to the writer equals the constant
    // defined in CoreConstants (OOS_RESET_FREQUENCY).  Because the field is
    // private we use reflection to read it.
    // -------------------------------------------------------------------------
    @Test
    public void testWriterUsesCoreConstantsResetFrequency() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Use reflection to obtain the private 'resetFrequency' field
        java.lang.reflect.Field field = AutoFlushingObjectWriter.class.getDeclaredField("resetFrequency");
        field.setAccessible(true);
        int resetFreq = (int) field.get(writer);

        assertEquals("Writer should be constructed with CoreConstants.OOS_RESET_FREQUENCY",
                CoreConstants.OOS_RESET_FREQUENCY, resetFreq);
    }
}
