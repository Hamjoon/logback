package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#getAppender(String)}.
 */
public class AsyncAppenderBase_getAppender_18_STest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it in the test. The {@code append} method is a no‑op because the
     * test only exercises the appender‑attachment logic.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testGetAppender() {
        // Arrange: create the async appender and a mock appender with a known name
        TestAsyncAppender asyncAppender = new TestAsyncAppender();
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // Act: attach the mock appender
        asyncAppender.addAppender(mockAppender);

        // Assert: the appender can be retrieved by its name
        Appender<Object> retrieved = asyncAppender.getAppender("myAppender");
        assertSame("The retrieved appender should be the same instance that was added",
                mockAppender, retrieved);

        // Assert: a non‑existent name yields null
        assertNull("Requesting an unknown appender name should return null",
                asyncAppender.getAppender("unknown"));
    }
}
