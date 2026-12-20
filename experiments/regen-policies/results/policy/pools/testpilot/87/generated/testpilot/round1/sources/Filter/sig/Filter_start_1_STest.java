package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_start_1_STest {

    // Minimal concrete implementation of the abstract Filter class
    private static class TestFilter extends Filter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // For the purpose of this test the decision is irrelevant
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void testStart() {
        TestFilter filter = new TestFilter();

        // Before start() the filter must not be started
        assertFalse("Filter should not be started initially", filter.isStarted());

        // Invoke start() and verify the state changes to started
        filter.start();
        assertTrue("Filter should be started after calling start()", filter.isStarted());

        // Calling start() again should leave the filter in the started state (idempotent)
        filter.start();
        assertTrue("Filter should remain started after a second start() call", filter.isStarted());

        // Stop the filter to ensure the lifecycle can be reversed
        filter.stop();
        assertFalse("Filter should not be started after stop()", filter.isStarted());
    }
}
