package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Filter_isStarted_2_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete Filter instance via an anonymous subclass
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Not relevant for this test
                return FilterReply.NEUTRAL;
            }
        };

        // Initially the filter should not be started
        assertThat("Filter should be not started initially", filter.isStarted(), Matchers.is(false));

        // Start the filter and verify the state changes to started
        filter.start();
        assertThat("Filter should be started after start()", filter.isStarted(), Matchers.is(true));

        // Stop the filter and verify the state reverts to not started
        filter.stop();
        assertThat("Filter should be not started after stop()", filter.isStarted(), Matchers.is(false));
    }
}
