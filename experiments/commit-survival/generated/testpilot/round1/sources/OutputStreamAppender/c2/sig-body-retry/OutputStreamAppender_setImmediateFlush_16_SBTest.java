package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_setImmediateFlush_16_SBTest {

    /**
     * Verifies that {@link OutputStreamAppender#setImmediateFlush(boolean)} correctly
     * controls whether the underlying {@link OutputStream} is flushed after an event is appended.
     */
    @Test
    public void testSetImmediateFlush() throws IOException {
        // ----- Arrange -------------------------------------------------------
        // Mock OutputStream to observe flush calls
        OutputStream osNoFlush = mock(OutputStream.class);
        OutputStream osFlush   = mock(OutputStream.class);

        // Simple Encoder that returns a constant byte array for any event
        Encoder<DeferredProcessingAware> encoder = new Encoder<DeferredProcessingAware>() {
            @Override public void init(OutputStream os) throws IOException {}
            @Override public void close() throws IOException {}
            @Override public byte[] encode(DeferredProcessingAware event) { return "msg".getBytes(); }
            @Override public byte[] headerBytes() { return null; }
            @Override public byte[] footerBytes() { return null; }
            @Override public void setContext(ch.qos.logback.core.Context context) {}
            @Override public ch.qos.logback.core.Context getContext() { return null; }
        };

        // Mock event – the content is irrelevant for this test
        DeferredProcessingAware event = mock(DeferredProcessingAware.class);

        // ----- Act & Assert for immediateFlush = false -----------------------
        OutputStreamAppender<DeferredProcessingAware> appenderFalse = new OutputStreamAppender<>();
        appenderFalse.setOutputStream(osNoFlush);
        appenderFalse.setEncoder(encoder);
        appenderFalse.setImmediateFlush(false); // the method under test
        appenderFalse.start();

        appenderFalse.append(event);

        // No flush should have been performed
        verify(osNoFlush, never()).flush();

        appenderFalse.stop();

        // ----- Act & Assert for immediateFlush = true ------------------------
        OutputStreamAppender<DeferredProcessingAware> appenderTrue = new OutputStreamAppender<>();
        appenderTrue.setOutputStream(osFlush);
        appenderTrue.setEncoder(encoder);
        appenderTrue.setImmediateFlush(true); // the method under test
        appenderTrue.start();

        appenderTrue.append(event);

        // Flush must have been invoked at least once
        verify(osFlush, atLeastOnce()).flush();

        appenderTrue.stop();
    }
}
