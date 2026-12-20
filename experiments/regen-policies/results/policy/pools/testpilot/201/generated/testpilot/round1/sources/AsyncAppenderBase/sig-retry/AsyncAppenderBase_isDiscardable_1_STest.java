package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the default implementation of {@link AsyncAppenderBase#isDiscardable(Object)}.
 * The method should always return {@code false}. In recent Logback versions the
 * default implementation no longer invokes {@code prepareForDeferredProcessing()}
 * on {@link DeferredProcessingAware} events, so the test only asserts the return
 * value.
 */
public class AsyncAppenderBase_isDiscardable_1_STest {

    @Test
    public void testIsDiscardable() {
        // Create a minimal concrete AsyncAppenderBase instance.
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for the test
            }
        };

        // 1️⃣ Event that implements DeferredProcessingAware – we expect the
        //    method to return false. No verification of a call to
        //    prepareForDeferredProcessing() is performed because the current
        //    default implementation does not invoke it.
        DeferredProcessingAware mockEvent = new DeferredProcessingAware() {
            @Override
            public void prepareForDeferredProcessing() {
                // no‑op
            }
        };
        boolean discardableWithDeferred = appender.isDiscardable(mockEvent);
        assertFalse("Default implementation should never discard events", discardableWithDeferred);

        // 2️⃣ Plain event that does NOT implement DeferredProcessingAware – the method
        //    should still return false and not throw any exception.
        Object plainEvent = new Object();
        boolean discardablePlain = appender.isDiscardable(plainEvent);
        assertFalse("Default implementation should never discard plain events", discardablePlain);
    }
}
