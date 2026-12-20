package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_subAppend_12_STest {

    @Test
    public void testSubAppend() throws Exception {
        // Create the appender instance (type parameter can be any DeferredProcessingAware)
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // Mock the encoder and a dummy logging event
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = (Encoder<DeferredProcessingAware>) mock(Encoder.class);
        DeferredProcessingAware event = mock(DeferredProcessingAware.class);

        // Stub the encoder to return a known byte array when encode() is called
        byte[] encodedBytes = new byte[]{0x01, 0x02, 0x03};
        when(encoder.encode(event)).thenReturn(encodedBytes);

        // Spy on a real OutputStream to verify that flush() and write() are invoked
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream outSpy = spy(realOut);

        // Wire the appender
        appender.setEncoder(encoder);
        appender.setOutputStream(outSpy);
        // immediateFlush defaults to true, but set it explicitly for clarity
        appender.setImmediateFlush(true);

        // Start the appender – this marks it as started and calls encoder.start()
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // Invoke the protected subAppend method (allowed because test is in the same package)
        appender.subAppend(event);

        // Verify that the encoder was asked to encode the event exactly once
        verify(encoder, times(1)).encode(event);

        // Verify that the output stream received the encoded bytes
        verify(outSpy, times(1)).write(encodedBytes);

        // Verify that the output stream was flushed exactly once
        verify(outSpy, times(1)).flush();

        // No further assertions are needed – the test passes if no exception is thrown.
    }
}
