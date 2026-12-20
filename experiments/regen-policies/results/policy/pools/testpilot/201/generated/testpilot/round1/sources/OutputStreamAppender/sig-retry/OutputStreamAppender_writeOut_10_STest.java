package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class OutputStreamAppender_writeOut_10_STest {

    /**
     * A thin subclass that makes the protected {@code writeOut} method public
     * so that it can be exercised from a test.
     */
    private static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {
        void publicWriteOut(E event) throws IOException {
            super.writeOut(event);
        }
    }

    /**
     * A minimal {@link Encoder} implementation that simply writes a constant
     * byte sequence to the supplied {@link OutputStream}. This allows us to
     * verify that {@code writeOut} forwards the event to the encoder and that
     * the encoder writes to the appender's output stream.
     */
    private static class ConstantStringEncoder<E> implements Encoder<E> {
        private OutputStream outputStream;

        @Override
        public void init(OutputStream os) {
            this.outputStream = os;
        }

        @Override
        public void close() throws IOException {
            // no‑op for this test
        }

        @Override
        public void encode(E event) throws IOException {
            // Write a known payload irrespective of the event content
            outputStream.write("encoded".getBytes(StandardCharsets.UTF_8));
        }

        @Override
        public byte[] headerBytes() {
            return null;
        }

        @Override
        public byte[] footerBytes() {
            return null;
        }
    }

    @Test
    public void testWriteOut() throws Exception {
        // Arrange: create the appender, encoder and a backing output stream
        TestableOutputStreamAppender<Object> appender = new TestableOutputStreamAppender<>();
        ConstantStringEncoder<Object> encoder = new ConstantStringEncoder<>();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        appender.setEncoder(encoder);
        appender.setOutputStream(baos);
        // start() will initialise the encoder with the output stream
        appender.start();

        // Act: invoke the method under test
        Object dummyEvent = new Object(); // the event content is irrelevant for this encoder
        appender.publicWriteOut(dummyEvent);

        // Assert: the output stream should contain the exact bytes written by the encoder
        String result = baos.toString("UTF-8");
        assertEquals("encoded", result);
    }
}
