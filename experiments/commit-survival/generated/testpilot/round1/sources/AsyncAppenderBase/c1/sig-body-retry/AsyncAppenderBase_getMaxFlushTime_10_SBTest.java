package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AsyncAppenderBase#getMaxFlushTime()}.
 */
public class AsyncAppenderBase_getMaxFlushTime_10_SBTest {

    @Test
    public void testGetMaxFlushTime() {
        // Create a minimal concrete subclass of the abstract AsyncAppenderBase
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing
            }
        };

        // Verify the default value (Logback defaults this to 1000 ms)
        int defaultValue = appender.getMaxFlushTime();
        assertThat("Default maxFlushTime should be 1000", defaultValue, Matchers.is(1000));

        // Change the value via the public setter and verify the getter reflects it
        int newValue = 1234;
        appender.setMaxFlushTime(newValue);
        assertThat("maxFlushTime should reflect the value set via setMaxFlushTime",
                appender.getMaxFlushTime(), Matchers.is(newValue));
    }
}
