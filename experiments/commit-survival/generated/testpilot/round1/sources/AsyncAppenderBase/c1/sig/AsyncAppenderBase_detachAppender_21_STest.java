package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#detachAppender(Appender)}.
 */
public class AsyncAppenderBase_detachAppender_21_STest {

    @Test
    public void testDetachAppender() {
        // Create a concrete AsyncAppenderBase instance (append is a no‑op)
        AsyncAppenderBase<Object> asyncAppender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };
        asyncAppender.start();

        // Mock an appender to attach/detach
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);

        // Attach the mock appender
        asyncAppender.addAppender(mockAppender);
        assertTrue("Appender should be attached after addAppender()", asyncAppender.isAttached(mockAppender));

        // Detach the appender – should return true and the appender is no longer attached
        assertTrue("detachAppender should return true for a previously attached appender",
                asyncAppender.detachAppender(mockAppender));
        assertFalse("Appender should no longer be attached after detachAppender",
                asyncAppender.isAttached(mockAppender));

        // Detaching again should return false because it is no longer present
        assertFalse("detachAppender should return false when the appender is not attached",
                asyncAppender.detachAppender(mockAppender));
    }
}
