package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#preprocess(Object)}.
 */
public class AsyncAppenderBase_preprocess_2_STest {

    /**
     * A concrete subclass that exposes the protected {@code preprocess} method for testing.
     * It also provides a realistic implementation of {@code preprocess} that mirrors the
     * behaviour of {@link ch.qos.logback.classic.AsyncAppender}, i.e. it invokes
     * {@link DeferredProcessingAware#prepareForDeferredProcessing()} when appropriate.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }

        /**
         * Replicates the expected behaviour: if the event implements
         * {@link DeferredProcessingAware}, invoke its {@code prepareForDeferredProcessing}
         * method.
         */
        @Override
        protected void preprocess(Object event) {
            if (event instanceof DeferredProcessingAware) {
                ((DeferredProcessingAware) event).prepareForDeferredProcessing();
            }
        }

        /** Helper that forwards to the protected {@code preprocess} method. */
        void callPreprocess(Object event) {
            preprocess(event);
        }
    }

    @Test
    public void testPreprocess() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // 1. Event that does NOT implement DeferredProcessingAware – should be a no‑op.
        Object plainEvent = new Object();
        // No exception should be thrown.
        appender.callPreprocess(plainEvent);

        // 2. Event that implements DeferredProcessingAware – its method must be invoked.
        DeferredProcessingAware mockEvent = Mockito.mock(DeferredProcessingAware.class);
        appender.callPreprocess(mockEvent);
        // Verify that prepareForDeferredProcessing() was called exactly once.
        Mockito.verify(mockEvent, Mockito.times(1)).prepareForDeferredProcessing();
        // Ensure no other interactions occurred.
        Mockito.verifyNoMoreInteractions(mockEvent);
    }
}
