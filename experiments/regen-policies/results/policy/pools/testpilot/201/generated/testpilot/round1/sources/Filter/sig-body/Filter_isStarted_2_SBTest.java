package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_isStarted_2_SBTest {

    // Minimal concrete implementation of the abstract Filter class
    private static class DummyFilter extends Filter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // For the purpose of this test the decision is irrelevant
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void testIsStarted() {
        DummyFilter filter = new DummyFilter();

        // Initially the filter should not be started
        assertFalse("Filter should be not started before start()", filter.isStarted());

        // After calling start(), isStarted() must return true
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // After calling stop(), isStarted() must return false again
        filter.stop();
        assertFalse("Filter should be not started after stop()", filter.isStarted());
    }
}
