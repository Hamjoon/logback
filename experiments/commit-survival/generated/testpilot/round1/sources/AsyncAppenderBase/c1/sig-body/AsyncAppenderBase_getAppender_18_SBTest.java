package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#getAppender(String)}.
 */
public class AsyncAppenderBase_getAppender_18_SBTest {

    @Test
    public void testGetAppender() {
        // Create a concrete AsyncAppenderBase instance (String events are sufficient for the test)
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op: we are only interested in the AppenderAttachable behaviour
            }
        };

        // 1. When no appender has been added, getAppender should return null
        assertNull("Expected null when no appender is attached", asyncAppender.getAppender("missing"));

        // 2. Add a mock appender with a known name
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");
        asyncAppender.addAppender(mockAppender);

        // 3. Retrieve the appender by its name – should be the same instance
        Appender<String> retrieved = asyncAppender.getAppender("myAppender");
        assertSame("The retrieved appender should be the one that was added", mockAppender, retrieved);

        // 4. Query with a different name – should still return null
        assertNull("Expected null for an unknown appender name", asyncAppender.getAppender("other"));
    }
}
