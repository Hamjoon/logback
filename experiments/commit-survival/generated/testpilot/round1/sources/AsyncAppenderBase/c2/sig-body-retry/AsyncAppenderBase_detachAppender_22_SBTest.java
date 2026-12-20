package ch.qos.logback.core;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#detachAppender(String)}.
 */
public class AsyncAppenderBase_detachAppender_22_SBTest {

    @Test
    public void testDetachAppender() {
        // Create a concrete instance of the abstract AsyncAppenderBase
        TestAsyncAppender asyncAppender = new TestAsyncAppender();

        // Mock an appender that will be attached to the AsyncAppenderBase
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // Attach the mock appender
        asyncAppender.addAppender(mockAppender);
        assertTrue(asyncAppender.isAttached(mockAppender));

        // Detach the existing appender – should return true
        boolean detachedExisting = asyncAppender.detachAppender("myAppender");
        assertTrue("Existing appender should be detached", detachedExisting);
        assertFalse("Appender should no longer be attached", asyncAppender.isAttached(mockAppender));

        // Attempt to detach a non‑existent appender – should return false
        boolean detachedMissing = asyncAppender.detachAppender("nonexistent");
        assertFalse("Non‑existent appender should not be detached", detachedMissing);
    }

    /**
     * Minimal concrete subclass of {@link AsyncAppenderBase} required for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only testing detachAppender logic.
        }
    }
}
