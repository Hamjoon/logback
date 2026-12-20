package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_isStarted_2_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete Filter implementation
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };

        // By default the filter should not be started
        assertFalse("Filter should be not started initially", filter.isStarted());

        // After calling start() it must report started
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // After calling stop() it must report not started again
        filter.stop();
        assertFalse("Filter should be not started after stop()", filter.isStarted());
    }
}
