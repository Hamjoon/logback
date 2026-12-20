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
        // Create a concrete instance of the abstract AsyncAppenderBase.
        AsyncAppenderBase<String> async = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for testing.
            }
        };

        // Mock two distinct appenders.
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        // Initially, no appender is attached.
        assertFalse("Appender1 should not be attached initially", async.isAttached(appender1));
        assertFalse("Appender2 should not be attached initially", async.isAttached(appender2));

        // Attach the first appender and verify.
        async.addAppender(appender1);
        assertTrue("Appender1 should be attached after addAppender", async.isAttached(appender1));
        assertFalse("Appender2 should still be unattached", async.isAttached(appender2));

        // Detach the first appender and verify it is no longer attached.
        async.detachAppender(appender1);
        assertFalse("Appender1 should not be attached after detachAppender", async.isAttached(appender1));
    }
}
