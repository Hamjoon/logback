package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests the default implementation of {@link AsyncAppenderBase#preprocess(Object)}.
 * In {@code AsyncAppenderBase} the method is a no‑op, therefore the {@code prepareForDeferredProcessing()}
 * method of a {@link DeferredProcessingAware} event must **not** be invoked.
 */
public class AsyncAppenderBase_preprocess_2_STest {

    /**
     * Concrete subclass that only implements the abstract {@code append} method.
     * It also exposes the protected {@code preprocess} method via a public wrapper.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<DeferredProcessingAware> {
        @Override
        protected void append(DeferredProcessingAware eventObject) {
            // No‑op: not needed for this test
        }

        /** Public wrapper to call the protected {@code preprocess} method. */
        public void callPreprocess(DeferredProcessingAware event) {
            super.preprocess(event);
        }
    }

    @Test
    public void testPreprocessDoesNotInvokeDeferredProcessing() {
        // Arrange: create a mock event that implements DeferredProcessingAware
        DeferredProcessingAware mockEvent = Mockito.mock(DeferredProcessingAware.class);

        // Instantiate the test appender
        TestAsyncAppender appender = new TestAsyncAppender();

        // Act: invoke preprocess via the public wrapper
        appender.callPreprocess(mockEvent);

        // Assert: the default implementation does nothing, so no interaction should occur
        Mockito.verifyNoInteractions(mockEvent);
    }
}
