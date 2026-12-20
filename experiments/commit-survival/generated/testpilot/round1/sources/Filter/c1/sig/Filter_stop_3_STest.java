package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_stop_3_STest {

    @Test
    public void testStop() {
        // Create a concrete Filter instance (Filter is abstract)
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Simple neutral decision – the actual value is irrelevant for this test
                return FilterReply.NEUTRAL;
            }
        };

        // Initially the filter should not be started
        assertFalse("Filter should be stopped initially", filter.isStarted());

        // Start the filter and verify it is started
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // Stop the filter and verify it is no longer started
        filter.stop();
        assertFalse("Filter should be stopped after stop()", filter.isStarted());

        // Calling stop() again must be safe and leave the state unchanged
        filter.stop();
        assertFalse("Filter should remain stopped after a second stop()", filter.isStarted());
    }
}
