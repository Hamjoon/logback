package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link OutputStreamAppender#subAppend(Object)}.
 */
public class OutputStreamAppender_subAppend_12_STest {

    /**
     * Verifies that {@code subAppend}:
     * <ul>
     *   <li>invokes {@code prepareForDeferredProcessing()} on events that implement {@link DeferredProcessingAware}</li>
     *   <li>delegates encoding to the configured {@link Encoder}</li>
     *   <li>flushes the underlying {@link OutputStream} when {@code immediateFlush} is true (the default)</li>
     * </ul>
     */
    @Test
    public void testSubAppend() throws IOException {
        // ----- arrange -------------------------------------------------------
        OutputStreamAppender<DummyEvent> appender = new OutputStreamAppender<>();

        @SuppressWarnings("unchecked")
        Encoder<DummyEvent> encoder = Mockito.mock(Encoder.class);
        OutputStream os = Mockito.mock(OutputStream.class);

        appender.setEncoder(encoder);
        appender.setOutputStream(os);
        // immediateFlush defaults to true, no need to change it
        appender.start();

        DummyEvent event = new DummyEvent();

        // ----- act -----------------------------------------------------------
        appender.subAppend(event);

        // ----- assert ---------------------------------------------------------
        // 1. Deferred processing must have been triggered
        assertTrue("prepareForDeferredProcessing should have been called", event.isPrepared());

        // 2. Encoder must have been asked to encode the event
        Mockito.verify(encoder).doEncode(event);

        // 3. The output stream must have been flushed
        Mockito.verify(os).flush();
    }

    /**
     * Simple event that implements {@link DeferredProcessingAware} so we can
     * verify that {@code subAppend} calls {@code prepareForDeferredProcessing()}.
     */
    static class DummyEvent implements DeferredProcessingAware {
        private boolean prepared = false;

        @Override
        public void prepareForDeferredProcessing() {
            prepared = true;
        }

        boolean isPrepared() {
            return prepared;
        }
    }
}
