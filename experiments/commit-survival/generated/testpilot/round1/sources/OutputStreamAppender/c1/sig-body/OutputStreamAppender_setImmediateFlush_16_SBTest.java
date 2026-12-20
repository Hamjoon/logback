package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class OutputStreamAppender_setImmediateFlush_16_SBTest {

    @Test
    public void testSetImmediateFlush() throws Exception {
        // Mock the OutputStream that the appender will write to
        OutputStream mockOut = Mockito.mock(OutputStream.class);

        // Mock an Encoder that simply returns a known byte array for any event
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        byte[] encoded = "test-message".getBytes(StandardCharsets.UTF_8);
        Mockito.when(mockEncoder.encode(Mockito.any())).thenReturn(encoded);
        // Encoder.start() is called by the appender; make it a no‑op
        Mockito.doNothing().when(mockEncoder).start();

        // Mock a logging event (the concrete type is irrelevant for this test)
        DeferredProcessingAware mockEvent = Mockito.mock(DeferredProcessingAware.class);

        // -------------------------------------------------
        // Scenario 1: immediateFlush = true  (flush should be called)
        // -------------------------------------------------
        OutputStreamAppender<DeferredProcessingAware> appenderTrue = new OutputStreamAppender<>();
        appenderTrue.setOutputStream(mockOut);
        appenderTrue.setEncoder(mockEncoder);
        appenderTrue.setImmediateFlush(true);
        appenderTrue.start();

        appenderTrue.doAppend(mockEvent);

        // Verify that the encoded bytes were written
        Mockito.verify(mockOut).write(encoded);
        // Verify that flush was invoked because immediateFlush is true
        Mockito.verify(mockOut).flush();

        // Reset interactions on the mock OutputStream for the next scenario
        Mockito.reset(mockOut);

        // -------------------------------------------------
        // Scenario 2: immediateFlush = false (flush should NOT be called)
        // -------------------------------------------------
        OutputStreamAppender<DeferredProcessingAware> appenderFalse = new OutputStreamAppender<>();
        appenderFalse.setOutputStream(mockOut);
        appenderFalse.setEncoder(mockEncoder);
        appenderFalse.setImmediateFlush(false);
        appenderFalse.start();

        appenderFalse.doAppend(mockEvent);

        // Verify that the encoded bytes were written
        Mockito.verify(mockOut).write(encoded);
        // Verify that flush was never invoked because immediateFlush is false
        Mockito.verify(mockOut, Mockito.never()).flush();
    }
}
