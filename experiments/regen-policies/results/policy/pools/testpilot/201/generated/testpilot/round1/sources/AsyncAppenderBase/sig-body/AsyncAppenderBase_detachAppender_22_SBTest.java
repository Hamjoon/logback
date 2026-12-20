package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code detachAppender(Appender<E>)} method of {@link AsyncAppenderBase}.
 * The method should delegate to the internal {@link AppenderAttachableImpl} and
 * return {@code true} when the appender was attached and successfully removed.
 */
public class AsyncAppenderBase_detachAppender_22_SBTest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} required for testing.
     */
    private static class StringAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op for the test
        }

        @Override
        public void start() {
            // No‑op for the test
        }

        @Override
        public void stop() {
            // No‑op for the test
        }
    }

    @Test
    public void testDetachAppender() {
        // Arrange: create a mock appender and attach it to the async appender
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = Mockito.mock(Appender.class);
        StringAsyncAppender asyncAppender = new StringAsyncAppender();

        // The appender must be attached before we can detach it
        asyncAppender.addAppender(mockAppender);
        assertTrue("Appender should be attached before detach", asyncAppender.isAttached(mockAppender));

        // Act: detach the appender
        boolean detached = asyncAppender.detachAppender(mockAppender);

        // Assert: the method should return true and the appender should no longer be attached
        assertTrue("detachAppender should return true for a previously attached appender", detached);
        assertFalse("Appender should no longer be attached after detach", asyncAppender.isAttached(mockAppender));
    }
}
