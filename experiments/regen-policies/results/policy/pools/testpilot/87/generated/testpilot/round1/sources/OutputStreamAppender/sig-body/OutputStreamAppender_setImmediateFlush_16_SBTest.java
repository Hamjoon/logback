package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;

/**
 * Tests for {@link OutputStreamAppender#setImmediateFlush(boolean)}.
 */
public class OutputStreamAppender_setImmediateFlush_16_SBTest {

    /**
     * Verifies that the {@code immediateFlush} flag controls whether the underlying
     * {@link OutputStream} is flushed after an event is appended.
     */
    @Test
    public void testSetImmediateFlush() throws Exception {
        // --- a tracking OutputStream that records flush calls -----------------
        class TrackingOutputStream extends OutputStream {
            private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
            private boolean flushed = false;

            @Override
            public void write(int b) throws IOException {
                delegate.write(b);
            }

            @Override
            public void flush() throws IOException {
                flushed = true;
                super.flush();
            }

            boolean isFlushed() {
                return flushed;
            }

            byte[] toByteArray() {
                return delegate.toByteArray();
            }

            void reset() {
                flushed = false;
                delegate.reset();
            }
        }

        // --- create a concrete OutputStreamAppender for testing ---------------
        TrackingOutputStream trackingOS = new TrackingOutputStream();

        OutputStreamAppender<DeferredProcessingAware> appender =
                new OutputStreamAppender<DeferredProcessingAware>() {
                    @Override
                    protected OutputStream getOutputStream() {
                        return trackingOS;
                    }
                };

        // --- mock an encoder that writes a known byte sequence ----------------
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = Mockito.mock(Encoder.class);
        byte[] payload = "test-message".getBytes("UTF-8");
        Mockito.when(encoder.encode(Mockito.any(DeferredProcessingAware.class))).thenReturn(payload);
        appender.setEncoder(encoder);

        // --- start the appender (required before appending) ------------------
        appender.start();

        // --- mock a logging event --------------------------------------------
        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);

        // 1) immediateFlush = false  -> no flush after append
        appender.setImmediateFlush(false);
        trackingOS.reset();
        appender.doAppend(event);
        assertFalse("OutputStream should NOT have been flushed when immediateFlush is false",
                trackingOS.isFlushed());
        assertArrayEquals("Payload must have been written even without flush",
                payload, trackingOS.toByteArray());

        // 2) immediateFlush = true   -> flush after append
        appender.setImmediateFlush(true);
        trackingOS.reset();
        appender.doAppend(event);
        assertTrue("OutputStream should have been flushed when immediateFlush is true",
                trackingOS.isFlushed());
        assertArrayEquals("Payload must have been written when immediateFlush is true",
                payload, trackingOS.toByteArray());

        // clean up
        appender.stop();
    }
}
