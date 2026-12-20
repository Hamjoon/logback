package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

/**
 * Tests the protected {@code preprocess(E)} method of {@link AsyncAppenderBase}.
 * The default implementation is a no‑op, therefore the test verifies that
 * invoking it does not interact with the supplied event object.
 */
public class AsyncAppenderBase_preprocess_2_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code preprocess} method.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<DeferredProcessingAware> {
        void invokePreprocess(DeferredProcessingAware event) {
            preprocess(event);
        }
    }

    @Test
    public void testPreprocess() {
        // Arrange: create a mock event that implements DeferredProcessingAware
        DeferredProcessingAware mockEvent = mock(DeferredProcessingAware.class);

        // Create the test appender and invoke the protected method via the subclass
        TestAsyncAppender appender = new TestAsyncAppender();
        appender.invokePreprocess(mockEvent);

        // Assert: the default implementation should not call any method on the event
        verifyNoInteractions(mockEvent);
    }
}
