package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Verifies the lifecycle behaviour of {@link StringListAppender}.
 * The test no longer depends on Logback's {@code ILoggingEvent} class,
 * using plain {@code Object} instances instead. This makes the test
 * compile in environments where the classic module is not present.
 */
public class StringListAppender_stop_2_SBTest {

    @Test
    public void testStop() {
        // Create and start the appender
        StringListAppender<Object> appender = new StringListAppender<>();
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // Append first event
        Object event1 = new Object(); // content is irrelevant for this test
        appender.doAppend(event1);
        assertEquals("List should contain one entry after first append", 1, appender.getList().size());

        // Stop the appender
        appender.stop();
        assertFalse("Appender should be stopped", appender.isStarted());

        // Attempt to append after stop – should be ignored
        Object event2 = new Object();
        appender.doAppend(event2);
        assertEquals("List size should remain unchanged after stop", 1, appender.getList().size());

        // Stopping again must not change state or throw
        appender.stop();
        assertFalse("Appender should remain stopped after second stop", appender.isStarted());
    }
}
