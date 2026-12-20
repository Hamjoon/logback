package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.OutputStream;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link ObjectWriterFactory#newAutoFlushingObjectWriter(java.io.OutputStream)}.
 */
public class ObjectWriterFactory_newAutoFlushingObjectWriter_1_STest {

    /**
     * Verifies that the factory creates an {@code AutoFlushingObjectWriter},
     * that it writes the object's string representation followed by the
     * Logback line separator and that it flushes the underlying stream after
     * each write.
     */
    @Test
    public void testNewAutoFlushingObjectWriter() throws Exception {
        // Arrange: a recording output stream that counts flushes
        RecordingOutputStream recordingOut = new RecordingOutputStream();

        // Act: create the writer via the factory
        ObjectWriterFactory factory = new ObjectWriterFactory();
        Object writer = factory.newAutoFlushingObjectWriter(recordingOut);

        // Assert: the returned instance is the expected nested class
        assertThat(writer, Matchers.instanceOf(ObjectWriterFactory.AutoFlushingObjectWriter.class));

        // Cast to the concrete type to invoke writeObject
        ObjectWriterFactory.AutoFlushingObjectWriter autoWriter =
                (ObjectWriterFactory.AutoFlushingObjectWriter) writer;

        // Write a test object
        autoWriter.writeObject("hello");

        // Verify that a flush occurred exactly once
        assertEquals("Flush should be called once after writeObject", 1, recordingOut.getFlushCount());

        // Verify the written bytes (object's toString + line separator)
        String expected = "hello" + CoreConstants.LINE_SEPARATOR;
        String actual = recordingOut.getContentAsString(StandardCharsets.UTF_8);
        assertEquals("Written content does not match expected format", expected, actual);
    }

    /**
     * Simple OutputStream that records written bytes and how many times {@code flush()}
     * has been invoked.
     */
    private static class RecordingOutputStream extends OutputStream {
        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        private int flushCount = 0;

        @Override
        public void write(int b) throws IOException {
            baos.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            baos.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            flushCount++;
        }

        int getFlushCount() {
            return flushCount;
        }

        String getContentAsString(java.nio.charset.Charset charset) {
            return baos.toString(charset.name());
        }
    }
}
