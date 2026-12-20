package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_stop_3_SBTest {

    @Test
    public void testStop() {
        // Create a concrete Filter instance (Filter is abstract)
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Simple implementation – always neutral
                return FilterReply.NEUTRAL;
            }
        };

        // The filter must be started first so that stop() has an effect
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // Invoke the method under test
        filter.stop();

        // Verify that the internal started flag has been cleared
        assertFalse("Filter should not be started after stop()", filter.isStarted());
    }
}
