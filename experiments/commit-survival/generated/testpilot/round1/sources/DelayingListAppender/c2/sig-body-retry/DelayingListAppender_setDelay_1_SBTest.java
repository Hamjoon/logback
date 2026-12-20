package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link DelayingListAppender#setDelay(int)}.
 */
public class DelayingListAppender_setDelay_1_SBTest {

    @Test
    public void testSetDelay() throws Exception {
        // Arrange: create the appender and a dummy logging event
        DelayingListAppender appender = new DelayingListAppender();
        Object dummyEvent = new Object();          // no need for a real ILoggingEvent
        int delayMs = 50; // a small but measurable delay

        // Act: configure the delay, start the appender and append an event
        appender.setDelay(delayMs);
        appender.start();

        long startNs = System.nanoTime();
        appender.doAppend(dummyEvent);
        long elapsedNs = System.nanoTime() - startNs;
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(elapsedNs);

        // Assert: the elapsed time is at least the configured delay
        assertThat("Appender should have delayed at least the configured amount",
                elapsedMs, Matchers.greaterThanOrEqualTo((long) delayMs));

        // Also verify that the event was actually stored in the underlying list
        assertTrue("Event should be added to the list after delay", appender.list.contains(dummyEvent));
    }
}
