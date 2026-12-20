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

    @Test
    public void testGetAppender() {
        // Create a concrete instance of the abstract AsyncAppenderBase
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for the purpose of this test
            }
        };

        // Mock two appenders with distinct names
        @SuppressWarnings("unchecked")
        Appender<String> firstAppender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(firstAppender.getName()).thenReturn("first");

        @SuppressWarnings("unchecked")
        Appender<String> secondAppender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(secondAppender.getName()).thenReturn("second");

        // Attach the mock appenders to the async appender
        asyncAppender.addAppender(firstAppender);
        asyncAppender.addAppender(secondAppender);

        // Verify that getAppender returns the correct instance for a known name
        assertSame("Should return the first appender", firstAppender,
                asyncAppender.getAppender("first"));
        assertSame("Should return the second appender", secondAppender,
                asyncAppender.getAppender("second"));

        // Verify that an unknown name yields null
        assertNull("Unknown name must return null", asyncAppender.getAppender("unknown"));
    }
}
