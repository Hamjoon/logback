package ch.qos.logback.core;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AsyncAppenderBase_detachAppender_22_STest {

    // Minimal concrete implementation of the abstract AsyncAppenderBase
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testDetachAppender() {
        // Arrange: create the async appender and a mock appender
        TestAsyncAppender asyncAppender = new TestAsyncAppender();

        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("myAppender");

        // Act: add the mock appender and then detach it
        asyncAppender.addAppender(mockAppender);
        assertNotNull("Appender should be attached before detach", asyncAppender.getAppender("myAppender"));

        boolean firstDetachResult = asyncAppender.detachAppender("myAppender");
        boolean secondDetachResult = asyncAppender.detachAppender("nonExisting");

        // Assert: verify correct behaviour
        assertTrue("detachAppender should return true for an existing appender", firstDetachResult);
        assertNull("Appender should no longer be attached after detach", asyncAppender.getAppender("myAppender"));
        assertFalse("detachAppender should return false for a non‑existing appender", secondDetachResult);
    }
}
