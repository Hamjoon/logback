package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_stop_3_SBTest {

    @Test
    public void testStop() {
        // Create a concrete Filter instance via an anonymous subclass
        Filter<String> filter = new Filter<String>() {
            @Override
            public FilterReply decide(String event) {
                // Simple implementation – always neutral
                return FilterReply.NEUTRAL;
            }
        };

        // Start the filter so that it is in the "started" state
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // Invoke the method under test
        filter.stop();

        // Verify that the filter is no longer started
        assertFalse("Filter should not be started after stop()", filter.isStarted());
    }
}
