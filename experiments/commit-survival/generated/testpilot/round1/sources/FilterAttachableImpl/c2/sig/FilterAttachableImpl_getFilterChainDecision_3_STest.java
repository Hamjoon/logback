package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class FilterAttachableImpl_getFilterChainDecision_3_STest {

    @Test
    public void testGetFilterChainDecision() {
        // -----------------------------------------------------------------
        // Scenario 1: No filters attached → decision must be NEUTRAL
        // -----------------------------------------------------------------
        FilterAttachableImpl<String> emptyAttachable = new FilterAttachableImpl<>();
        String event = "sample-event";
        FilterReply decisionNoFilters = emptyAttachable.getFilterChainDecision(event);
        assertThat(decisionNoFilters, is(FilterReply.NEUTRAL));

        // -----------------------------------------------------------------
        // Scenario 2: Multiple filters, first non‑NEUTRAL decides the outcome
        // -----------------------------------------------------------------
        // Create three mock filters
        @SuppressWarnings("unchecked")
        Filter<String> filter1 = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> filter2 = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> filter3 = mock(Filter.class);

        // Stub their decide() behaviour
        when(filter1.decide(event)).thenReturn(FilterReply.NEUTRAL);
        when(filter2.decide(event)).thenReturn(FilterReply.ACCEPT);
        // filter3 should never be consulted, but we stub it anyway
        when(filter3.decide(event)).thenReturn(FilterReply.DENY);

        // Attach filters in order
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(filter1);
        attachable.addFilter(filter2);
        attachable.addFilter(filter3);

        // Invoke the method under test
        FilterReply decision = attachable.getFilterChainDecision(event);

        // Verify that the decision is the first non‑NEUTRAL (ACCEPT)
        assertThat(decision, is(FilterReply.ACCEPT));

        // Verify interaction order: filter1 and filter2 are called, filter3 is not
        verify(filter1, times(1)).decide(event);
        verify(filter2, times(1)).decide(event);
        verify(filter3, never()).decide(event);
    }
}
