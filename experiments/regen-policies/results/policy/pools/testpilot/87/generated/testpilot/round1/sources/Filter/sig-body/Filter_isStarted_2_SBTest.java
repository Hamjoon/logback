package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Filter#isStarted()}.
 */
public class Filter_isStarted_2_SBTest {

    @Test
    public void testIsStarted() {
        // Create a concrete Filter instance via an anonymous subclass.
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Not relevant for this test.
                return FilterReply.NEUTRAL;
            }
        };

        // Initially the filter has not been started.
        assertThat("Filter should be not started initially", filter.isStarted(), Matchers.is(false));

        // Start the filter and verify the state.
        filter.start();
        assertThat("Filter should be started after start()", filter.isStarted(), Matchers.is(true));

        // Stop the filter and verify the state returns to false.
        filter.stop();
        assertThat("Filter should be not started after stop()", filter.isStarted(), Matchers.is(false));
    }
}
