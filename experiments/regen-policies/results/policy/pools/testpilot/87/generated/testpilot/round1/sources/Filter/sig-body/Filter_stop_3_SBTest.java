package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_stop_3_SBTest {

    @Test
    public void testStop() {
        // Create a concrete Filter instance via an anonymous subclass
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Simple neutral decision – the actual logic is irrelevant for this test
                return FilterReply.NEUTRAL;
            }
        };

        // Initially the filter should not be started
        assertFalse("Filter should be initially stopped", filter.isStarted());

        // Start the filter and verify the state
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // Stop the filter and verify the state changes to stopped
        filter.stop();
        assertFalse("Filter should be stopped after stop()", filter.isStarted());

        // Stopping again should leave it stopped without throwing
        filter.stop();
        assertFalse("Filter should remain stopped after a second stop()", filter.isStarted());
    }
}
