package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Tests for {@link OutputStreamAppender#setImmediateFlush(boolean)}.
 */
public class OutputStreamAppender_setImmediateFlush_16_STest {

    /**
     * Verifies that the {@code immediateFlush} flag controls whether the underlying
     * {@link java.io.OutputStream} is flushed after each event is appended.
     */
    @Test
    public void testSetImmediateFlush() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – a tracking OutputStream that records flush calls
        // --------------------------------------------------------------------
        class TrackingByteArrayOutputStream extends ByteArrayOutputStream {
            boolean flushed = false;

            @Override
            public void flush() {
                flushed = true;
                try {
                    super.flush();          // super.flush() declares IOException
                } catch (IOException e) {
                    // This should never happen for ByteArrayOutputStream,
                    // but we wrap it to satisfy the compiler.
                    throw new RuntimeException(e);
                }
            }

            void resetFlag() {
                flushed = false;
            }
        }

        TrackingByteArrayOutputStream trackingStream = new TrackingByteArrayOutputStream();

        // --------------------------------------------------------------------
        // Arrange – a mock encoder that returns a constant byte array
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = Mockito.mock(Encoder.class);
        byte[] encodedBytes = "log-message".getBytes("UTF-8");
        Mockito.when(mockEncoder.encode(Mockito.any(DeferredProcessingAware.class)))
               .thenReturn(encodedBytes);
        // Encoder.start() is called by the appender; make it a no‑op.
        Mockito.doNothing().when(mockEncoder).start();

        // --------------------------------------------------------------------
        // Arrange – a mock logging event
        // --------------------------------------------------------------------
        DeferredProcessingAware mockEvent = Mockito.mock(DeferredProcessingAware.class);

        // --------------------------------------------------------------------
        // Act & Assert – immediateFlush = true  (should flush)
        // --------------------------------------------------------------------
        OutputStreamAppender<DeferredProcessingAware> appenderTrue = new OutputStreamAppender<>();
        appenderTrue.setOutputStream(trackingStream);
        appenderTrue.setEncoder(mockEncoder);
        appenderTrue.setImmediateFlush(true);
        appenderTrue.start();

        trackingStream.resetFlag();
        appenderTrue.doAppend(mockEvent);
        assertTrue("OutputStream should be flushed when immediateFlush is true",
                trackingStream.flushed);

        appenderTrue.stop();

        // --------------------------------------------------------------------
        // Act & Assert – immediateFlush = false (should NOT flush)
        // --------------------------------------------------------------------
        // Use a fresh stream to avoid residual state.
        TrackingByteArrayOutputStream trackingStream2 = new TrackingByteArrayOutputStream();

        OutputStreamAppender<DeferredProcessingAware> appenderFalse = new OutputStreamAppender<>();
        appenderFalse.setOutputStream(trackingStream2);
        appenderFalse.setEncoder(mockEncoder);
        appenderFalse.setImmediateFlush(false);
        appenderFalse.start();

        trackingStream2.resetFlag();
        appenderFalse.doAppend(mockEvent);
        assertFalse("OutputStream should NOT be flushed when immediateFlush is false",
                trackingStream2.flushed);

        appenderFalse.stop();
    }
}
