package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link UnsynchronizedAppenderBase#getFilterChainDecision(Object)}.
 */
public class UnsynchronizedAppenderBase_getFilterChainDecision_11_STest {

    @Test
    public void testGetFilterChainDecision() {
        // --------------------------------------------------------------------
        // 1) When no filters are attached the decision must be NEUTRAL.
        // --------------------------------------------------------------------
        UnsynchronizedAppenderBase<String> appenderNoFilters = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op – we are only interested in the filter chain logic
            }
        };
        FilterReply decisionNoFilters = appenderNoFilters.getFilterChainDecision("event");
        assertEquals("Expected NEUTRAL when no filters are present",
                FilterReply.NEUTRAL, decisionNoFilters);

        // --------------------------------------------------------------------
        // 2) With several filters the first non‑NEUTRAL reply should be returned.
        //    The order is: NEUTRAL → DENY → ACCEPT (the ACCEPT should never be
        //    consulted because DENY short‑circuits the chain).
        // --------------------------------------------------------------------
        UnsynchronizedAppenderBase<String> appenderWithFilters = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op – we are only interested in the filter chain logic
            }
        };

        // mock filters
        @SuppressWarnings("unchecked")
        Filter<String> filterNeutral = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> filterDeny = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> filterAccept = (Filter<String>) Mockito.mock(Filter.class);

        // stub their decide(...) behaviour
        Mockito.when(filterNeutral.decide(Mockito.anyString()))
               .thenReturn(FilterReply.NEUTRAL);
        Mockito.when(filterDeny.decide(Mockito.anyString()))
               .thenReturn(FilterReply.DENY);
        Mockito.when(filterAccept.decide(Mockito.anyString()))
               .thenReturn(FilterReply.ACCEPT);

        // attach filters in the order they should be evaluated
        appenderWithFilters.addFilter(filterNeutral);
        appenderWithFilters.addFilter(filterDeny);
        appenderWithFilters.addFilter(filterAccept);

        // invoke the method under test
        FilterReply decisionWithFilters = appenderWithFilters.getFilterChainDecision("event");

        // verify that the chain stopped at the DENY filter
        assertEquals("The first non‑NEUTRAL reply (DENY) should be returned",
                FilterReply.DENY, decisionWithFilters);

        // also verify that the ACCEPT filter was never consulted
        Mockito.verify(filterAccept, Mockito.never()).decide(Mockito.anyString());
    }
}
