package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Tests for {@link OutputStreamAppender#setImmediateFlush(boolean)}.
 */
public class OutputStreamAppender_setImmediateFlush_16_STest {

    /**
     * Verifies that when {@code immediateFlush} is {@code true} the appender flushes the
     * underlying {@link OutputStream} after each event, and when it is {@code false}
     * no flush occurs.
     */
    @Test
    public void testSetImmediateFlush() throws Exception {
        // --- arrange ---------------------------------------------------------
        // a mock event (the concrete type is irrelevant for the test)
        DeferredProcessingAware mockEvent = Mockito.mock(DeferredProcessingAware.class);

        // a mock encoder that returns a deterministic byte array
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        byte[] payload = "test".getBytes("UTF-8");
        Mockito.when(mockEncoder.encode(mockEvent)).thenReturn(payload);

        // a tracking OutputStream that counts flush invocations
        class TrackingOutputStream extends OutputStream {
            int flushCount = 0;
            @Override public void write(int b) throws IOException { /* discard */ }
            @Override public void write(byte[] b) throws IOException { /* discard */ }
            @Override public void write(byte[] b, int off, int len) throws IOException { /* discard */ }
            @Override public void flush() throws IOException { flushCount++; }
        }
        TrackingOutputStream trackingStream = new TrackingOutputStream();

        // a small concrete subclass that lets us inject the OutputStream
        class TestableOutputStreamAppender extends OutputStreamAppender<DeferredProcessingAware> {
            void setOutputStream(OutputStream os) { this.outputStream = os; }
        }
        TestableOutputStreamAppender appender = new TestableOutputStreamAppender();
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(trackingStream);

        // --- act & assert for immediateFlush = true -------------------------
        appender.setImmediateFlush(true);
        appender.start();                     // prepares the appender
        appender.doAppend(mockEvent);         // triggers write + possible flush
        assertEquals("Flush should be called once when immediateFlush is true",
                1, trackingStream.flushCount);

        // reset state for the second part of the test
        trackingStream.flushCount = 0;
        appender.stop();                      // stop to allow re‑configuration
        appender.setImmediateFlush(false);
        appender.start();
        appender.doAppend(mockEvent);
        assertEquals("Flush should NOT be called when immediateFlush is false",
                0, trackingStream.flushCount);
    }
}
