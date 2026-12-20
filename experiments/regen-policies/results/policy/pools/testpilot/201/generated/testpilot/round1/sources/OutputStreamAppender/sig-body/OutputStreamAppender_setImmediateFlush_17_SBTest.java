package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_setImmediateFlush_17_SBTest {

    @Test
    public void testSetImmediateFlush() throws Exception {
        // Create the appender under test
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // Mock the underlying OutputStream
        OutputStream mockOut = mock(OutputStream.class);
        appender.setOutputStream(mockOut);

        // Mock an Encoder that returns a known byte array
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>) mock(Encoder.class);
        byte[] payload = "test-message".getBytes("UTF-8");
        when(mockEncoder.encode(any(DeferredProcessingAware.class))).thenReturn(payload);
        appender.setEncoder(mockEncoder);

        // Mock a logging event (any DeferredProcessingAware will do)
        DeferredProcessingAware mockEvent = mock(DeferredProcessingAware.class);

        // ---- Test with immediateFlush = false ----
        appender.setImmediateFlush(false);
        appender.start();               // initialise internal state
        appender.append(mockEvent);     // invoke the append logic

        // Verify that the payload was written but flush was NOT called
        verify(mockOut, times(1)).write(eq(payload), eq(0), eq(payload.length));
        verify(mockOut, never()).flush();

        // Reset interactions for the next part of the test
        reset(mockOut);

        // ---- Test with immediateFlush = true ----
        appender.setImmediateFlush(true);
        appender.append(mockEvent);     // second append with flushing enabled

        // Verify that the payload was written and flush was called exactly once
        InOrder inOrder = inOrder(mockOut);
        inOrder.verify(mockOut, times(1)).write(eq(payload), eq(0), eq(payload.length));
        inOrder.verify(mockOut, times(1)).flush();

        // Clean up
        appender.stop();
    }
}
