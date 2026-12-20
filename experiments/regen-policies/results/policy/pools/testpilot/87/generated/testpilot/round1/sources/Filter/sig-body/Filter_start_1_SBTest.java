package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_start_1_SBTest {

    @Test
    public void testStart() {
        // Create a minimal concrete Filter implementation
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Simple neutral decision – the actual logic is irrelevant for this test
                return FilterReply.NEUTRAL;
            }
        };

        // Before start() the filter must not be marked as started
        assertFalse("Filter should not be started initially", filter.isStarted());

        // Invoke the method under test
        filter.start();

        // After start() the filter must report that it is started
        assertTrue("Filter should be started after calling start()", filter.isStarted());

        // Calling start() again should leave the state unchanged (still started)
        filter.start();
        assertTrue("Filter should remain started after a second start() call", filter.isStarted());
    }
}
