package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderBase#getFilterChainDecision(Object)}.
 */
public class AppenderBase_getFilterChainDecision_11_STest {

    @Test
    public void testGetFilterChainDecision() {
        // Create a concrete AppenderBase instance for String events.
        AppenderBase<String> appender = new AppenderBase<String>() {
            @Override
            public void start() { }
            @Override
            public void stop() { }
            @Override
            protected void append(String eventObject) { }
        };

        // Mock filters.
        @SuppressWarnings("unchecked")
        Filter<String> filter1 = Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> filter2 = Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> filter3 = Mockito.mock(Filter.class);

        // Event to be filtered.
        String event = "test-event";

        // Scenario 1: first filter NEUTRAL, second DENY, third ACCEPT.
        Mockito.when(filter1.decide(event)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(filter2.decide(event)).thenReturn(FilterReply.DENY);
        Mockito.when(filter3.decide(event)).thenReturn(FilterReply.ACCEPT);

        // Attach filters in order.
        appender.addFilter(filter1);
        appender.addFilter(filter2);
        appender.addFilter(filter3);

        // The decision should be the first non‑NEUTRAL reply, i.e., DENY.
        FilterReply decision = appender.getFilterChainDecision(event);
        assertEquals("Expected DENY as the first non‑NEUTRAL reply", FilterReply.DENY, decision);

        // Scenario 2: all filters return NEUTRAL → overall NEUTRAL.
        appender.clearAllFilters();
        Mockito.when(filter1.decide(event)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(filter2.decide(event)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(filter3.decide(event)).thenReturn(FilterReply.NEUTRAL);
        appender.addFilter(filter1);
        appender.addFilter(filter2);
        appender.addFilter(filter3);

        decision = appender.getFilterChainDecision(event);
        assertEquals("All filters NEUTRAL should yield NEUTRAL", FilterReply.NEUTRAL, decision);
    }
}
