package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#detachAppender(String)}.
 */
public class AsyncAppenderBase_detachAppender_22_SBTest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} required for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the attach/detach behaviour.
        }
    }

    @Test
    public void testDetachAppender() {
        // Arrange: create the async appender and a mock child appender.
        TestAsyncAppender asyncAppender = new TestAsyncAppender();

        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("testAppender");

        // Add the mock appender so that it can later be detached.
        asyncAppender.addAppender(mockAppender);

        // Act & Assert: detaching an existing appender should return true.
        assertTrue("Existing appender should be detached", asyncAppender.detachAppender("testAppender"));

        // Act & Assert: detaching a non‑existent appender should return false.
        assertFalse("Non‑existent appender should not be detached", asyncAppender.detachAppender("unknown"));
    }
}
