package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#detachAppender(Appender)}.
 */
public class AsyncAppenderBase_detachAppender_22_STest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} that
     * simply discards the logging event. This allows us to exercise the
     * attach/detach logic without dealing with the asynchronous worker thread.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the attachable behaviour.
        }
    }

    @Test
    public void testDetachAppender() {
        // Arrange: create the async appender and a mock appender to attach.
        TestAsyncAppender asyncAppender = new TestAsyncAppender();
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);

        // Act & Assert: attach the mock appender and verify it is attached.
        asyncAppender.addAppender(mockAppender);
        assertTrue("Appender should be attached after addAppender()", asyncAppender.isAttached(mockAppender));

        // Detach the attached appender – expect true and the appender no longer attached.
        boolean detachResult = asyncAppender.detachAppender(mockAppender);
        assertTrue("detachAppender should return true for an attached appender", detachResult);
        assertFalse("Appender should no longer be attached after detach", asyncAppender.isAttached(mockAppender));

        // Attempt to detach the same appender again – expect false because it is no longer attached.
        boolean secondDetachResult = asyncAppender.detachAppender(mockAppender);
        assertFalse("detachAppender should return false when the appender is not attached", secondDetachResult);
    }
}
