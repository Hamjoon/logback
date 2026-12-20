package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_isStarted_2_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete Filter instance
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };

        // Before start() the filter must report not started
        assertFalse("Filter should not be started initially", filter.isStarted());

        // After start() the filter must report started
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // After stop() the filter must report not started again
        filter.stop();
        assertFalse("Filter should not be started after stop()", filter.isStarted());
    }
}
