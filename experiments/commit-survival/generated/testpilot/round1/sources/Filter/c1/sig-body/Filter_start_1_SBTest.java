package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_start_1_SBTest {

    @Test
    public void testStart() {
        // Create a concrete instance of the abstract Filter class
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Simple neutral decision – the actual logic is irrelevant for this test
                return FilterReply.NEUTRAL;
            }
        };

        // Verify the filter is not started initially
        assertFalse("Filter should not be started before start() is called", filter.isStarted());

        // Invoke the method under test
        filter.start();

        // Verify that the filter reports it has been started
        assertTrue("Filter should be started after start() is called", filter.isStarted());
    }
}
