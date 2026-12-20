package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.InterruptUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import ch.qos.logback.core.Appender;

/**
 * Tests for {@link AsyncAppenderBase#detachAppender(ch.qos.logback.core.Appender)}.
 */
public class AsyncAppenderBase_detachAppender_21_STest {

    @Test
    public void testDetachAppender() {
        // Create a concrete AsyncAppenderBase instance (the class is abstract)
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for the purpose of the test
            }
        };

        // Mock an Appender that we can attach/detach
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);

        // Initially the appender list is empty
        assertEquals("Appender list should start empty", 0, asyncAppender.getAppenderCount());

        // Attach the mock appender
        asyncAppender.addAppender(mockAppender);
        assertEquals("Appender list should contain one element after add", 1, asyncAppender.getAppenderCount());

        // Detach the appender – should return true and remove it from the list
        boolean firstDetachResult = asyncAppender.detachAppender(mockAppender);
        assertTrue("First detach should return true", firstDetachResult);
        assertEquals("Appender list should be empty after successful detach", 0, asyncAppender.getAppenderCount());

        // The detach operation must not stop the appender (detach only removes it)
        Mockito.verify(mockAppender, Mockito.never()).stop();

        // Trying to detach the same appender again should return false
        boolean secondDetachResult = asyncAppender.detachAppender(mockAppender);
        assertFalse("Second detach should return false because the appender is no longer attached", secondDetachResult);
    }
}
