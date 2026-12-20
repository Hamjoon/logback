package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Filter_isStarted_2_STest {

    // Simple concrete implementation of the abstract Filter class
    private static class DummyFilter extends Filter<Object> {
        @Override
        public FilterReply decide(Object event) {
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void testIsStarted() {
        DummyFilter filter = new DummyFilter();

        // Initially the filter should not be started
        assertThat("Filter should be not started before start()", filter.isStarted(), is(false));

        // After calling start(), the filter should report as started
        filter.start();
        assertThat("Filter should be started after start()", filter.isStarted(), is(true));

        // After calling stop(), the filter should report as not started again
        filter.stop();
        assertThat("Filter should be not started after stop()", filter.isStarted(), is(false));
    }
}
