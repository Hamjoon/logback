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

    // Minimal concrete implementation of the abstract AsyncAppenderBase
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testGetAppender() {
        // create the async appender under test
        TestAsyncAppender asyncAppender = new TestAsyncAppender();

        // create a mock appender and give it a name
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // attach the mock appender
        asyncAppender.addAppender(mockAppender);

        // positive case: the appender can be retrieved by its name
        Appender<String> retrieved = asyncAppender.getAppender("myAppender");
        assertSame("Appender should be found by its name", mockAppender, retrieved);

        // negative case: unknown name returns null
        assertNull("Unknown name must yield null", asyncAppender.getAppender("unknown"));
    }
}
