package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Tests the protected {@code subAppend(E)} method of {@link OutputStreamAppender}.
 */
public class OutputStreamAppender_subAppend_12_SDTest {

    /**
     * Verifies that {@code subAppend} encodes the event, writes the resulting bytes
     * to the configured {@link OutputStream}, and flushes the stream when
     * {@code immediateFlush} is true.
     */
    @Test
    public void testSubAppend() throws IOException {
        // --- Arrange ---------------------------------------------------------
        // a simple event (the concrete type is irrelevant for the test)
        @SuppressWarnings("unchecked")
        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);

        // encoder that returns a known byte array
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = Mockito.mock(Encoder.class);
        final byte[] encodedBytes = "logback-test".getBytes("UTF-8");
        Mockito.when(encoder.encode(event)).thenReturn(encodedBytes);

        // custom OutputStream that records written bytes and flush calls
        class RecordingOutputStream extends OutputStream {
            private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
            int flushCount = 0;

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

            byte[] toByteArray() {
                return baos.toByteArray();
            }
        }
        RecordingOutputStream recordingOut = new RecordingOutputStream();

        // instantiate the appender and wire the dependencies
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();
        appender.setEncoder(encoder);
        appender.setOutputStream(recordingOut);
        // immediateFlush defaults to true, but we set it explicitly for clarity
        appender.setImmediateFlush(true);
        appender.start(); // marks the appender as started

        // --- Act -------------------------------------------------------------
        appender.subAppend(event);

        // --- Assert ----------------------------------------------------------
        // verify that the encoder was invoked exactly once with the event
        Mockito.verify(encoder, Mockito.times(1)).encode(event);

        // verify that the bytes produced by the encoder were written to the stream
        assertArrayEquals("The bytes written to the stream must match the encoder output",
                encodedBytes, recordingOut.toByteArray());

        // verify that the stream was flushed exactly once
        assertEquals("The output stream should be flushed once when immediateFlush is true",
                1, recordingOut.flushCount);
    }
}
