package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the default implementation of {@link AsyncAppenderBase#isDiscardable(Object)}.
 * The method should always return {@code false} and, when the event implements
 * {@link DeferredProcessingAware}, it must invoke {@code prepareForDeferredProcessing()}.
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
        //    method to be called exactly once and the result to be false.
        DeferredProcessingAware mockEvent = Mockito.mock(DeferredProcessingAware.class);
        boolean discardableWithDeferred = appender.isDiscardable(mockEvent);
        assertFalse("Default implementation should never discard events", discardableWithDeferred);
        Mockito.verify(mockEvent, Mockito.times(1)).prepareForDeferredProcessing();

        // 2️⃣ Plain event that does NOT implement DeferredProcessingAware – the method
        //    should still return false and not throw any exception.
        Object plainEvent = new Object();
        boolean discardablePlain = appender.isDiscardable(plainEvent);
        assertFalse("Default implementation should never discard plain events", discardablePlain);
    }
}
