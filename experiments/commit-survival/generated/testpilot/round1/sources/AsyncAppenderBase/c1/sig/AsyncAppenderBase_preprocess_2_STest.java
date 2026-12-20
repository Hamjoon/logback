package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// ch.qos.logback.core.AsyncAppenderBase
// protected void preprocess(E eventObject)
public class AsyncAppenderBase_preprocess_2_STest {

    // Concrete subclass that exposes the protected preprocess method
    private static class TestAsyncAppender extends AsyncAppenderBase<DeferredProcessingAware> {
        @Override
        protected void append(DeferredProcessingAware eventObject) {
            // No‑op: not needed for this test
        }

        // Public wrapper to invoke the protected method
        public void callPreprocess(DeferredProcessingAware event) {
            super.preprocess(event);
        }
    }

    @Test
    public void testPreprocess() {
        // Arrange: create a mock event that implements DeferredProcessingAware
        DeferredProcessingAware mockEvent = Mockito.mock(DeferredProcessingAware.class);

        // Instantiate the test appender
        TestAsyncAppender appender = new TestAsyncAppender();

        // Act: invoke preprocess via the public wrapper
        appender.callPreprocess(mockEvent);

        // Assert: verify that prepareForDeferredProcessing() was called exactly once
        Mockito.verify(mockEvent, Mockito.times(1)).prepareForDeferredProcessing();
    }
}
