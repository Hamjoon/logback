package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#isAttached(Appender)}.
 */
public class AsyncAppenderBase_isAttached_20_STest {

    @Test
    public void testIsAttached() {
        // Create a concrete AsyncAppenderBase instance (the class is abstract)
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for testing
            }
        };

        // Mock an Appender<String>
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);

        // Initially the appender is not attached
        assertFalse("Appender should not be attached initially", asyncAppender.isAttached(mockAppender));

        // Attach the mock appender
        asyncAppender.addAppender(mockAppender);
        assertTrue("Appender should be attached after addAppender()", asyncAppender.isAttached(mockAppender));

        // Detach the mock appender
        asyncAppender.detachAppender(mockAppender);
        assertFalse("Appender should not be attached after detachAppender()", asyncAppender.isAttached(mockAppender));
    }
}
