package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.net.AutoFlushingObjectWriter;
import ch.qos.logback.core.net.ObjectWriterFactory;
import org.junit.Test;

import java.io.*;

import static org.junit.Assert.*;

public class ObjectWriterFactoryTest {

    /**
     * Public method extracted from ObjectWriterFactory:
     * <pre>
     * public AutoFlushingObjectWriter newAutoFlushingObjectWriter(OutputStream outputStream) throws IOException
     * </pre>
     */

    /**
     * Basic happy‑path test.
     * <p>
     * Verifies that the factory creates a non‑null {@link AutoFlushingObjectWriter},
     * that the writer can successfully write an object and that the written bytes
     * can be read back with an {@link ObjectInputStream}.
     * </p>
     */
    @Test
    public void testNewAutoFlushingObjectWriter_HappyPath() throws Exception {
        // Arrange – a simple in‑memory output stream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        ObjectWriterFactory factory = new ObjectWriterFactory();

        // Act – create the writer
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Assert – writer is not null
        assertNotNull("Factory should return a non‑null writer", writer);

        // Write a test object
        String payload = "test‑payload";
        writer.write(payload);
        // AutoFlushingObjectWriter flushes on every write, but we close explicitly
        writer.close();

        // Verify that the bytes can be deserialized to the original object
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        Object readBack = ois.readObject();

        assertEquals("Deserialized object must equal the original payload", payload, readBack);
    }

    /**
     * Edge‑case test: passing {@code null} as the OutputStream.
     * <p>
     * The JDK {@link ObjectOutputStream} constructor will throw a {@link NullPointerException}
     * when the underlying stream is {@code null}. The factory does not guard against it,
     * therefore the test expects a NPE.
     * </p>
     */
    @Test(expected = NullPointerException.class)
    public void testNewAutoFlushingObjectWriter_NullOutputStream() throws Exception {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        factory.newAutoFlushingObjectWriter(null);
    }

    /**
     * Edge‑case test: underlying {@link OutputStream} throws {@link IOException}
     * during the construction of {@link ObjectOutputStream}.
     * <p>
     * The factory method declares {@code throws IOException}, so the exception must be
     * propagated to the caller.
     * </p>
     */
    @Test
    public void testNewAutoFlushingObjectWriter_OutputStreamThrowsIOException() {
        // A custom OutputStream that fails on any write operation
        class FailingOutputStream extends OutputStream {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced failure");
            }
        }

        ObjectWriterFactory factory = new ObjectWriterFactory();
        OutputStream failing = new FailingOutputStream();

        try {
            factory.newAutoFlushingObjectWriter(failing);
            fail("Expected IOException to be thrown from factory method");
        } catch (IOException e) {
            // Expected path – verify the message comes from our stream
            assertEquals("forced failure", e.getMessage());
        }
    }

    /**
     * Additional sanity test: verify that the writer respects the reset frequency
     * constant from {@link CoreConstants#OOS_RESET_FREQUENCY}.
     * <p>
     * The reset frequency is passed to the {@link AutoFlushingObjectWriter}
     * constructor but is not exposed publicly. We can indirectly verify that the
     * writer does not throw an exception when writing a number of objects that
     * exceeds the reset frequency (the writer internally resets the stream after
     * the configured number of writes). The test writes {@code N+1} objects where
     * {@code N = CoreConstants.OOS_RESET_FREQUENCY} and ensures no exception.
     * </p>
     */
    @Test
    public void testWriterHandlesResetFrequencyGracefully() throws Exception {
        int resetFreq = CoreConstants.OOS_RESET_FREQUENCY;
        // Use a ByteArrayOutputStream to capture the data
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectWriterFactory factory = new ObjectWriterFactory();
        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        // Write resetFreq + 1 simple objects
        for (int i = 0; i <= resetFreq; i++) {
            writer.write("msg-" + i);
        }
        writer.close();

        // If no exception was thrown the test passes.
        // As an extra check, we can attempt to read back the first object.
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        Object first = ois.readObject();
        assertEquals("msg-0", first);
    }
}
