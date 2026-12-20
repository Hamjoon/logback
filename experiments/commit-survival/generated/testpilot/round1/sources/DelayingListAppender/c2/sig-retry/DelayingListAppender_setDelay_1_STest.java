package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DelayingListAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link DelayingListAppender#setDelay(int)}.
 */
public class DelayingListAppender_setDelay_1_STest {

    @Test
    public void testSetDelay() {
        // --------------------------------------------------------------------
        // 1) Verify that the default delay (0 ms) does not introduce a noticeable pause.
        // --------------------------------------------------------------------
        DelayingListAppender<Object> noDelayAppender = new DelayingListAppender<>();
        noDelayAppender.setDelay(0);
        noDelayAppender.start();

        // Use a generic mock object – the appender does not depend on the concrete type.
        Object mockEvent = Mockito.mock(Object.class);

        long startNanos = System.nanoTime();
        noDelayAppender.doAppend(mockEvent);
        long elapsedNanos = System.nanoTime() - startNanos;

        // Expect the elapsed time to be well below 50 ms (i.e., no artificial delay).
        assertThat("Elapsed time with delay=0 should be minimal",
                elapsedNanos, Matchers.lessThan(TimeUnit.MILLISECONDS.toNanos(50)));

        noDelayAppender.stop();

        // --------------------------------------------------------------------
        // 2) Verify that a configured delay (e.g., 200 ms) is respected.
        // --------------------------------------------------------------------
        final int configuredDelayMs = 200;
        DelayingListAppender<Object> delayedAppender = new DelayingListAppender<>();
        delayedAppender.setDelay(configuredDelayMs);
        delayedAppender.start();

        startNanos = System.nanoTime();
        delayedAppender.doAppend(mockEvent);
        elapsedNanos = System.nanoTime() - startNanos;

        // The elapsed time should be at least the configured delay.
        assertThat("Elapsed time should be >= configured delay",
                elapsedNanos, Matchers.greaterThanOrEqualTo(TimeUnit.MILLISECONDS.toNanos(configuredDelayMs)));

        delayedAppender.stop();
    }
}
