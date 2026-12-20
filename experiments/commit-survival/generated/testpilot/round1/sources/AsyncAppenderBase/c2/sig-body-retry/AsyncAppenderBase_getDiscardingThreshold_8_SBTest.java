package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AsyncAppenderBase#getDiscardingThreshold()}.
 */
public class AsyncAppenderBase_getDiscardingThreshold_8_SBTest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it and exercise the getter/setter for the discarding threshold.
     */
    private static class MinimalAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the threshold logic.
        }
    }

    @Test
    public void testGetDiscardingThreshold() {
        MinimalAsyncAppender appender = new MinimalAsyncAppender();

        // Verify the default value (Logback defaults this to -1, meaning “disabled”).
        int defaultThreshold = appender.getDiscardingThreshold();
        assertEquals("Default discarding threshold should be -1 (disabled)", -1, defaultThreshold);
        // The default is negative, so we also assert that it is not a positive value.
        assertThat("Default discarding threshold should be negative or zero", defaultThreshold,
                Matchers.lessThanOrEqualTo(0));

        // Change the threshold and verify the getter reflects the new value.
        int newThreshold = 123;
        appender.setDiscardingThreshold(newThreshold);
        assertEquals("Getter should return the value set via setter", newThreshold,
                appender.getDiscardingThreshold());
    }
}
