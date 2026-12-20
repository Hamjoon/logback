package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.OutputStream;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ObjectWriterFactory}.
 *
 * The tests cover:
 * 1. Normal creation of an {@link AutoFlushingObjectWriter}.
 * 2. Basic functional verification that the writer can actually serialize an object.
 * 3. Edge‑case handling when a {@code null} {@link OutputStream} is supplied.
 * 4. Propagation of {@link IOException} that occurs while the {@link java.io.ObjectOutputStream}
 *    writes its header.
 *
 * No external mocking frameworks are used – all objects are created through the
 * public constructors and factory methods that are part of the supplied source code.
 */
public class ObjectWriterFactoryTest {

    /**
     * Helper {@link OutputStream} that deliberately throws an {@link IOException}
     * on every attempt to write. Used to verify that {@link ObjectWriterFactory}
     * propagates I/O errors that happen during the construction of the
     * underlying {@link java.io.ObjectOutputStream}.
     */
    private static class FailingOutputStream extends OutputStream {
        @Override
        public void write(int b) throws IOException {
            throw new IOException("forced failure");
        }
    }

    /**
     * 1️⃣  Verify that a normal {@link ByteArrayOutputStream} yields a non‑null
     * {@link AutoFlushingObjectWriter} instance.
     */
    @Test
    public void testNewAutoFlushingObjectWriterReturnsWriter() throws IOException {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        assertNotNull("Factory should return a non‑null writer", writer);
        assertTrue("Returned writer must be an instance of AutoFlushingObjectWriter",
                writer instanceof AutoFlushingObjectWriter);
    }

    /**
     * 2️⃣  Confirm that the writer can successfully serialize an object and that the
     * resulting byte stream can be deserialized back to the original value.
     */
    @Test
    public void testWriterCanSerializeAndDeserializeObject() throws IOException, ClassNotFoundException {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(baos);

        String original = "logback‑test‑string";
        writer.write(original);          // write the object

        // Now read the bytes back and verify the content
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        Object readBack = ois.readObject();

        assertEquals("The deserialized object must equal the original", original, readBack);
    }

    /**
     * 3️⃣  Edge case – passing {@code null} as the {@link OutputStream} should result
     * in a {@link NullPointerException}. The JDK constructor of {@link java.io.ObjectOutputStream}
     * throws NPE before it can throw an {@link IOException}.
     */
    @Test(expected = NullPointerException.class)
    public void testNullOutputStreamThrowsNPE() throws IOException {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        factory.newAutoFlushingObjectWriter(null);
    }

    /**
     * 4️⃣  Edge case – an {@link OutputStream} that throws an {@link IOException}
     * during the creation of the {@link java.io.ObjectOutputStream} must cause the
     * factory method to propagate that exception.
     */
    @Test(expected = IOException.class)
    public void testOutputStreamIOExceptionPropagates() throws IOException {
        ObjectWriterFactory factory = new ObjectWriterFactory();
        OutputStream failing = new FailingOutputStream();

        // The constructor of ObjectOutputStream writes a stream header,
        // which will trigger the IOException from FailingOutputStream.
        factory.newAutoFlushingObjectWriter(failing);
    }
}
