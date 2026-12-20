package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderBase#getFilterChainDecision(Object)}.
 */
public class AppenderBase_getFilterChainDecision_11_STest {

    @Test
    public void testGetFilterChainDecision() {
        // Create a concrete AppenderBase instance (String events)
        AppenderBase<String> appender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for testing
            }
        };

        // ---------- Scenario 1: NEUTRAL then ACCEPT ----------
        // Mock two filters
        @SuppressWarnings("unchecked")
        Filter<String> filter1 = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> filter2 = (Filter<String>) Mockito.mock(Filter.class);

        // Define behaviour
        Mockito.when(filter1.decide(Mockito.anyString())).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(filter2.decide(Mockito.anyString())).thenReturn(FilterReply.ACCEPT);

        // Attach filters
        appender.addFilter(filter1);
        appender.addFilter(filter2);

        // Invoke the method under test
        FilterReply decision = appender.getFilterChainDecision("event1");

        // Verify the decision is ACCEPT (the first non‑NEUTRAL reply)
        assertThat(decision, is(FilterReply.ACCEPT));

        // Verify each filter was consulted exactly once
        Mockito.verify(filter1, Mockito.times(1)).decide("event1");
        Mockito.verify(filter2, Mockito.times(1)).decide("event1");

        // ---------- Scenario 2: DENY short‑circuits the chain ----------
        // Reset the appender's filter list
        appender.clearAllFilters();

        // New mocks for a fresh scenario
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> laterFilter = (Filter<String>) Mockito.mock(Filter.class);

        // Define behaviour: first filter returns DENY, second would return ACCEPT if called
        Mockito.when(denyFilter.decide(Mockito.anyString())).thenReturn(FilterReply.DENY);
        Mockito.when(laterFilter.decide(Mockito.anyString())).thenReturn(FilterReply.ACCEPT);

        // Attach filters in order
        appender.addFilter(denyFilter);
        appender.addFilter(laterFilter);

        // Invoke again
        FilterReply decision2 = appender.getFilterChainDecision("event2");

        // The decision must be DENY and the later filter must not be invoked
        assertThat(decision2, is(FilterReply.DENY));
        Mockito.verify(denyFilter, Mockito.times(1)).decide("event2");
        Mockito.verify(laterFilter, Mockito.never()).decide(Mockito.anyString());
    }
}
