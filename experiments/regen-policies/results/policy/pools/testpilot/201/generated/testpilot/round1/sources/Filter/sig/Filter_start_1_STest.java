package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Filter#start()} method.
 */
public class Filter_start_1_STest {

    @Test
    public void testStart() {
        // Create a minimal concrete Filter implementation.
        Filter<String> filter = new Filter<String>() {
            @Override
            public FilterReply decide(String event) {
                // The decision logic is irrelevant for this test.
                return FilterReply.NEUTRAL;
            }
        };

        // Before start() the filter must not be started.
        assertFalse("Filter should be not started initially", filter.isStarted());

        // Invoke start() and verify the state changes to started.
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // Calling start() again must leave the filter in the started state.
        filter.start();
        assertThat("Filter should remain started after a second start()", filter.isStarted(),
                Matchers.is(true));
    }
}
