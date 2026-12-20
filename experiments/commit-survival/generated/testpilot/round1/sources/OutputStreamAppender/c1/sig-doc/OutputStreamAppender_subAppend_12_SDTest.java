package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class OutputStreamAppender_subAppend_12_SDTest {

    /**
     * A thin concrete subclass that exposes the protected {@code subAppend} method
     * for testing purposes.
     */
    private static class TestAppender extends OutputStreamAppender<DeferredProcessingAware> {
        void callSubAppend(DeferredProcessingAware event) {
            super.subAppend(event);
        }
    }

    @Test
    public void testSubAppend() throws Exception {
        // Mock the encoder to return a known byte array for any event.
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = Mockito.mock(Encoder.class);
        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);
        byte[] encoded = "log-message".getBytes(StandardCharsets.UTF_8);
        Mockito.when(encoder.encode(event)).thenReturn(encoded);

        // Mock the output stream so we can verify interactions.
        OutputStream output = Mockito.mock(OutputStream.class);

        // Set up the appender with the mocked components.
        TestAppender appender = new TestAppender();
        appender.setEncoder(encoder);
        appender.setOutputStream(output);
        appender.setImmediateFlush(true);
        appender.start(); // required to initialise the appender

        // Exercise the protected subAppend method via the public wrapper.
        appender.callSubAppend(event);

        // Verify that the encoded bytes were written and that a flush occurred.
        Mockito.verify(output).write(encoded);
        Mockito.verify(output).flush();
    }
}
