package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_start_1_STest {

    @Test
    public void testStart() {
        // Create a concrete Filter instance (Filter is abstract)
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Simple neutral decision – the actual logic is irrelevant for this test
                return FilterReply.NEUTRAL;
            }
        };

        // Before start the filter must report not started
        assertFalse("Filter should not be started before start() is called", filter.isStarted());

        // Invoke start()
        filter.start();

        // After start the filter must report started
        assertTrue("Filter should be started after start() is called", filter.isStarted());

        // Calling start() again must leave the state unchanged (still started)
        filter.start();
        assertTrue("Filter should remain started after a second start() call", filter.isStarted());
    }
}
