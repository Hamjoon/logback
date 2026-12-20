package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Filter_stop_3_STest {

    @Test
    public void testStop() {
        // Create a minimal concrete Filter instance
        Filter<String> filter = new Filter<String>() {
            @Override
            public FilterReply decide(String event) {
                return FilterReply.NEUTRAL;
            }
        };

        // Initially the filter is not started
        assertFalse("Filter should be stopped initially", filter.isStarted());

        // Start the filter and verify the state
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // Stop the filter and verify the state
        filter.stop();
        assertFalse("Filter should be stopped after stop()", filter.isStarted());

        // Stopping again must be idempotent and leave the filter stopped
        filter.stop();
        assertFalse("Filter should remain stopped after a second stop()", filter.isStarted());

        // Additional Hamcrest assertion for completeness
        assertThat(filter.isStarted(), Matchers.is(false));
    }
}
