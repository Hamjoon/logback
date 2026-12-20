package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.net.AutoFlushingObjectWriter;
import ch.qos.logback.core.net.ObjectWriterFactory;
import org.junit.Test;

import java.io.*;

import static org.junit.Assert.*;

public class ObjectWriterFactoryTest {

    /**
     * Public method extracted from {@link ObjectWriterFactory}:
     *
     * <pre>
     * public AutoFlushingObjectWriter newAutoFlushingObjectWriter(OutputStream outputStream) throws IOException
     * </pre>
     */

    /**
     * Basic functionality test.
     *
     * <p>Verifies that a non‑null {@link AutoFlushingObjectWriter} is returned when a
     * valid {@link OutputStream} is supplied and that the writer can successfully
     * serialize and deserialize a simple object (a {@link String}).</p>
     */
    @Test
    public void testNewAutoFlushingObjectWriter_basicUsage() throws Exception {
        // Arrange – a normal in‑memory stream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();

        // Act – create the writer
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Assert – writer is not null
        assertNotNull("Factory should return a non‑null writer", writer);

        // Use the writer to write a serializable object
        String original = "logback-test";
        writer.write(original);
        writer.flush(); // AutoFlushingObjectWriter flushes on every write, but explicit call is safe

        // Verify that the bytes written can be read back as the original object
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        Object deserialized = ois.readObject();

        assertEquals("Deserialized object must equal the original", original, deserialized);
    }

    /**
     * Edge case – passing {@code null} as the {@link OutputStream}.
     *
     * <p>The constructor of {@link ObjectOutputStream} will throw a {@link NullPointerException}
     * when given a {@code null} stream. The factory does not guard against this, so the
     * exception should propagate.</p>
     */
    @Test(expected = NullPointerException.class)
    public void testNewAutoFlushingObjectWriter_nullOutputStream() throws Exception {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        factory.newAutoFlushingObjectWriter(null);
    }

    /**
     * Edge case – underlying {@link OutputStream} throws {@link IOException}
     * during the write of the stream header performed by {@link ObjectOutputStream}
     * constructor.
     *
     * <p>A custom {@link OutputStream} implementation is used that throws an
     * {@link IOException} on any write operation. The factory method is expected
     * to propagate this exception.</p>
     */
    @Test(expected = IOException.class)
    public void testNewAutoFlushingObjectWriter_ioExceptionDuringConstruction() throws Exception {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        OutputStream faulty = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced failure");
            }
        };
        factory.newAutoFlushingObjectWriter(faulty);
    }

    /**
     * Additional verification that the writer respects the reset frequency
     * constant indirectly.
     *
     * <p>We write {@code CoreConstants.OOS_RESET_FREQUENCY + 1} objects to the
     * writer. If the reset logic were faulty, the stream would become corrupted.
     * The test reads back the last written object to ensure the stream remains
     * readable.</p>
     */
    @Test
    public void testNewAutoFlushingObjectWriter_respectsResetFrequency() throws Exception {
        // Arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Act – write many objects (more than the reset frequency)
        int count = CoreConstants.OOS_RESET_FREQUENCY + 1;
        for (int i = 0; i < count; i++) {
            writer.write("msg-" + i);
        }
        writer.flush();

        // Assert – read back the last object
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        // Skip all but the last object
        Object obj = null;
        for (int i = 0; i < count; i++) {
            obj = ois.readObject();
        }
        assertEquals("The last object should be correctly deserialized",
                "msg-" + (count - 1), obj);
    }
}
