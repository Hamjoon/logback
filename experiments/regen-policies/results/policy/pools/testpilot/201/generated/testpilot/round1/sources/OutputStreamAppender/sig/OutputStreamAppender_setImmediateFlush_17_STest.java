package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_setImmediateFlush_17_STest {

    // Simple Encoder that always returns the same byte array for any event.
    private static class TestEncoder implements Encoder<DeferredProcessingAware> {
        private boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public byte[] encode(DeferredProcessingAware event) {
            return "test".getBytes();
        }

        @Override
        public byte[] headerBytes() {
            return new byte[0];
        }

        @Override
        public byte[] footerBytes() {
            return new byte[0];
        }
    }

    @Test
    public void testSetImmediateFlush() throws IOException {
        // Mock the underlying OutputStream
        OutputStream mockOs = Mockito.mock(OutputStream.class);

        // Mock a logging event (the concrete type is irrelevant for this test)
        DeferredProcessingAware mockEvent = Mockito.mock(DeferredProcessingAware.class);

        // Create the appender and wire it up
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();
        appender.setOutputStream(mockOs);
        appender.setEncoder(new TestEncoder());

        // ---- Test with immediateFlush = false (no flush after each append) ----
        appender.setImmediateFlush(false);
        appender.start();

        // Append once
        appender.doAppend(mockEvent);

        // Verify that write was performed but flush was NOT called
        verify(mockOs, atLeastOnce()).write(any(byte[].class));
        verify(mockOs, never()).flush();

        // Reset interactions for the next phase
        reset(mockOs);

        // ---- Test with immediateFlush = true (flush after each append) ----
        appender.setImmediateFlush(true);

        // Append again
        appender.doAppend(mockEvent);

        // Verify that write was performed and flush was called exactly once
        verify(mockOs, atLeastOnce()).write(any(byte[].class));
        verify(mockOs, times(1)).flush();

        // Clean up
        appender.stop();
    }
}
