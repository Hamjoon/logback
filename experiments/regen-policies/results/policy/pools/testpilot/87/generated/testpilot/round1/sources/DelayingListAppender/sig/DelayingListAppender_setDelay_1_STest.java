package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DelayingListAppender;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link DelayingListAppender#setDelay(int)}.
 */
public class DelayingListAppender_setDelay_1_STest {

    @Test
    public void testSetDelay() {
        // -----------------------------------------------------------------
        // 1. Verify that a positive delay actually pauses the thread.
        // -----------------------------------------------------------------
        DelayingListAppender appenderWithDelay = new DelayingListAppender();
        int delayMs = 150;                     // the delay we will set
        appenderWithDelay.setDelay(delayMs);
        appenderWithDelay.start();             // required before doAppend

        ILoggingEvent mockEvent = Mockito.mock(ILoggingEvent.class);

        long start = System.currentTimeMillis();
        appenderWithDelay.doAppend(mockEvent);
        long elapsed = System.currentTimeMillis() - start;

        // The elapsed time should be at least the configured delay.
        assertThat("Elapsed time should be >= configured delay",
                (long) elapsed, Matchers.greaterThanOrEqualTo((long) delayMs));

        appenderWithDelay.stop();

        // -----------------------------------------------------------------
        // 2. Verify that a zero delay does not introduce a noticeable pause.
        // -----------------------------------------------------------------
        DelayingListAppender appenderNoDelay = new DelayingListAppender();
        appenderNoDelay.setDelay(0);
        appenderNoDelay.start();

        long startZero = System.currentTimeMillis();
        appenderNoDelay.doAppend(mockEvent);
        long elapsedZero = System.currentTimeMillis() - startZero;

        // With no delay we expect the operation to finish quickly (well below 50 ms).
        assertThat("Elapsed time with zero delay should be small",
                (long) elapsedZero, Matchers.lessThan(50L));

        appenderNoDelay.stop();
    }
}
