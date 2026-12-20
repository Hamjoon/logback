package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_setOutputStream_8_SDTest {

    @Test
    public void testSetOutputStream() throws Exception {
        // Create the appender under test
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // Mock an Encoder that always returns the same byte array
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = mock(Encoder.class);
        byte[] expectedBytes = "log-message".getBytes(StandardCharsets.UTF_8);
        when(encoder.encode(any(DeferredProcessingAware.class))).thenReturn(expectedBytes);
        // Encoder.start() and stop() are called by the appender; they can be no‑ops
        doNothing().when(encoder).start();
        doNothing().when(encoder).stop();

        // Install the mock encoder
        appender.setEncoder(encoder);

        // Mock the OutputStream that will receive the encoded bytes
        OutputStream mockOutputStream = mock(OutputStream.class);

        // Set the output stream – this is the method we are testing
        appender.setOutputStream(mockOutputStream);

        // Start the appender (initialises encoder, etc.)
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // Mock a log event (DeferredProcessingAware)
        DeferredProcessingAware event = mock(DeferredProcessingAware.class);

        // Append the event – this should cause the encoder to be invoked and the
        // resulting bytes written to the mock output stream
        appender.doAppend(event);

        // Verify that the encoder was called
        verify(encoder, times(1)).encode(event);

        // Capture the bytes written to the output stream
        ArgumentCaptor<byte[]> writtenCaptor = ArgumentCaptor.forClass(byte[].class);
        verify(mockOutputStream, times(1)).write(writtenCaptor.capture());
        assertArrayEquals("Written bytes must match encoder output", expectedBytes, writtenCaptor.getValue());

        // By default immediateFlush is true, so flush should be called once
        verify(mockOutputStream, times(1)).flush();

        // Clean up
        appender.stop();
        assertFalse("Appender should be stopped", appender.isStarted());
        // The appender should close the stream when stopped
        verify(mockOutputStream, times(1)).close();
    }
}
