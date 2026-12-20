package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_start_1_STest {

    @Test
    public void testStart() {
        // Create a concrete Filter instance (Filter is abstract) with a trivial decide implementation.
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };

        // Before start, the filter should not be marked as started.
        assertFalse("Filter should not be started before start() is called", filter.isStarted());

        // Invoke the start method.
        filter.start();

        // After start, the filter must report that it is started.
        assertTrue("Filter should be started after start() is called", filter.isStarted());

        // Calling start again should leave the filter in the started state (idempotent).
        filter.start();
        assertTrue("Filter should remain started after a second start() call", filter.isStarted());
    }
}
