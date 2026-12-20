package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link DelayingListAppender#setDelay(int)}.
 */
public class DelayingListAppender_setDelay_1_SBTest {

    @Test
    public void testSetDelay() {
        // Arrange: create the appender and configure a delay
        DelayingListAppender<ILoggingEvent> appender = new DelayingListAppender<>();
        int delayMs = 200;                     // 200 ms delay
        appender.setDelay(delayMs);
        appender.start();

        // Use a mock logging event
        ILoggingEvent mockEvent = Mockito.mock(ILoggingEvent.class);

        // Act: append the event while measuring elapsed time
        long startNs = System.nanoTime();
        appender.append(mockEvent);
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs);

        // Assert: the elapsed time should be at least the configured delay
        assertTrue("Appender should have delayed at least " + delayMs + " ms, but only delayed " + elapsedMs + " ms",
                elapsedMs >= delayMs);

        // Also verify that the event was actually added to the underlying list
        assertThat(appender.list, Matchers.hasItem(mockEvent));
    }
}
