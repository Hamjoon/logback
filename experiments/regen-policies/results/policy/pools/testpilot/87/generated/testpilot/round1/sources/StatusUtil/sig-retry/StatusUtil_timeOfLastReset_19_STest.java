package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusUtil#timeOfLastReset()}.
 */
public class StatusUtil_timeOfLastReset_19_STest {

    @Test
    public void testTimeOfLastReset() {
        // Create an instance of StatusUtil (the methods are instance methods, not static).
        StatusUtil statusUtil = new StatusUtil();

        // Capture the timestamp before any reset – the default should be non‑negative.
        long beforeReset = statusUtil.timeOfLastReset();
        assertTrue("Initial time should be non‑negative", beforeReset >= 0);

        // Perform a reset using a mocked Context.
        Context mockContext = Mockito.mock(Context.class);
        statusUtil.reset(mockContext);

        // Capture the timestamp after the reset.
        long afterReset = statusUtil.timeOfLastReset();

        // The timestamp must have moved forward.
        assertTrue("Timestamp after reset should be >= timestamp before reset",
                afterReset >= beforeReset);

        // The new timestamp should be close to the current system time (within a couple of seconds).
        long now = System.currentTimeMillis();
        assertThat(afterReset, Matchers.greaterThanOrEqualTo(now - 2000));
        assertThat(afterReset, Matchers.lessThanOrEqualTo(now + 2000));
    }
}
