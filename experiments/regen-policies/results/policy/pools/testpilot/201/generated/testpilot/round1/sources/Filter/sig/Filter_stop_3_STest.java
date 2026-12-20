package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_stop_3_STest {

    @Test
    public void testStop() {
        // Create a concrete Filter instance via an anonymous subclass
        Filter<String> filter = new Filter<String>() {
            @Override
            public FilterReply decide(String event) {
                // Simple implementation that always returns NEUTRAL
                return FilterReply.NEUTRAL;
            }
        };

        // The filter should not be started initially
        assertFalse("Filter should be initially stopped", filter.isStarted());

        // Start the filter and verify it is started
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // Stop the filter and verify it is no longer started
        filter.stop();
        assertFalse("Filter should be stopped after stop()", filter.isStarted());

        // Calling stop() again must remain safe and keep the filter stopped
        filter.stop();
        assertFalse("Filter should remain stopped after a second stop()", filter.isStarted());
    }
}
