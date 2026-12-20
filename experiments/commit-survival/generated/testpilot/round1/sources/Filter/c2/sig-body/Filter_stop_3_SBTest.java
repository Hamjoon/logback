package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_stop_3_SBTest {

    // Simple concrete implementation of the abstract Filter class
    private static class DummyFilter extends Filter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // For the purpose of this test the decision does not matter
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void testStop() {
        DummyFilter filter = new DummyFilter();

        // Ensure the filter is started first
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // Invoke stop() and verify the internal state changes accordingly
        filter.stop();
        assertFalse("Filter should not be started after stop()", filter.isStarted());
    }
}
