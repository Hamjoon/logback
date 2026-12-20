package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#getAppender(String)}.
 */
public class AsyncAppenderBase_getAppender_19_STest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op – we are only interested in the attachable behaviour.
        }
    }

    @Test
    public void testGetAppender() {
        // Arrange: create the async appender and a mock appender to attach.
        TestAsyncAppender asyncAppender = new TestAsyncAppender();

        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // Act: attach the mock appender.
        asyncAppender.addAppender(mockAppender);

        // Assert: getAppender should return the attached appender when the name matches.
        Appender<String> found = asyncAppender.getAppender("myAppender");
        assertSame("Appender with matching name should be returned", mockAppender, found);

        // Assert: getAppender should return null for an unknown name.
        assertNull("Unknown appender name should yield null", asyncAppender.getAppender("unknown"));

        // Assert: after removing the appender, getAppender should again return null.
        asyncAppender.detachAppender(mockAppender);
        assertNull("Detached appender should no longer be found", asyncAppender.getAppender("myAppender"));
    }
}
