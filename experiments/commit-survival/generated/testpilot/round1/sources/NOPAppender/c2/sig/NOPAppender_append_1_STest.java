package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NOPAppender#append(Object)}.
 * The NOPAppender is a no‑op implementation, so the test verifies that
 * calling {@code append} does not change the appender's state,
 * does not throw any exception, and does not affect attached filters.
 */
public class NOPAppender_append_1_STest {

    @Test
    public void testAppend() {
        // Create a NOPAppender for String events
        NOPAppender<String> appender = new NOPAppender<>();

        // 1. Verify that the appender is not started initially
        assertFalse("Appender should not be started before start()", appender.isStarted());

        // 2. Call append before the appender is started – should be a no‑op and not throw
        try {
            appender.append("event-before-start");
        } catch (Exception e) {
            fail("append() before start() should not throw, but threw: " + e);
        }

        // 3. Start the appender
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // 4. Ensure there are no attached filters (NOPAppender does not add any)
        assertThat("Appender should have no attached filters", appender.getCopyOfAttachedFiltersList(),
                Matchers.empty());

        // 5. Call append while the appender is started – still a no‑op
        try {
            appender.append("test-event");
        } catch (Exception e) {
            fail("append() after start() should not throw, but threw: " + e);
        }

        // 6. Verify that the appender remains started and unchanged
        assertTrue("Appender should remain started after append()", appender.isStarted());
        assertThat("Appender should still have no attached filters after append()", 
                appender.getCopyOfAttachedFiltersList(), Matchers.empty());

        // 7. Stop the appender and call append again – still a no‑op
        appender.stop();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
        try {
            appender.append("event-after-stop");
        } catch (Exception e) {
            fail("append() after stop() should not throw, but threw: " + e);
        }
    }
}
