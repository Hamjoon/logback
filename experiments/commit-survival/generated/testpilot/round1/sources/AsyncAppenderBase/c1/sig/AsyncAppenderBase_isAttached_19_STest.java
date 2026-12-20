package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#isAttached(Appender)}.
 */
public class AsyncAppenderBase_isAttached_19_STest {

    @Test
    public void testIsAttached() {
        // Create a concrete instance of the abstract AsyncAppenderBase
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for testing
            }
        };

        // Mock two distinct appenders
        @SuppressWarnings("unchecked")
        Appender<String> appenderA = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appenderB = (Appender<String>) Mockito.mock(Appender.class);

        // Initially, neither appender is attached
        assertFalse("Appender A should not be attached initially", asyncAppender.isAttached(appenderA));
        assertFalse("Appender B should not be attached initially", asyncAppender.isAttached(appenderB));

        // Attach appenderA and verify the state
        asyncAppender.addAppender(appenderA);
        assertTrue("Appender A should be attached after addAppender", asyncAppender.isAttached(appenderA));
        assertFalse("Appender B should still be unattached", asyncAppender.isAttached(appenderB));

        // Detach appenderA and verify it is no longer attached
        asyncAppender.detachAppender(appenderA);
        assertFalse("Appender A should not be attached after detachAppender", asyncAppender.isAttached(appenderA));
    }
}
