package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_start_1_SBTest {

    @Test
    public void testStart() {
        // Create a concrete Filter instance via an anonymous subclass
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Simple implementation for testing purposes
                return FilterReply.NEUTRAL;
            }
        };

        // Before start() the filter must not be marked as started
        assertFalse("Filter should not be started before start()", filter.isStarted());

        // Call the method under test
        filter.start();

        // After start() the filter must report that it is started
        assertTrue("Filter should be started after start()", filter.isStarted());
    }
}
