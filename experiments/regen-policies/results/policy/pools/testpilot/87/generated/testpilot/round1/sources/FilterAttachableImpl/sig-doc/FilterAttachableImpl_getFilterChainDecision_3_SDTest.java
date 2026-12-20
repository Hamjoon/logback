package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#getFilterChainDecision(Object)}.
 */
public class FilterAttachableImpl_getFilterChainDecision_3_SDTest {

    @Test
    public void testGetFilterChainDecision() {
        // -----------------------------------------------------------------
        // Scenario 1: first non‑neutral decision is ACCEPT
        // -----------------------------------------------------------------
        // Create a FilterAttachableImpl for String events
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // Mock three filters
        @SuppressWarnings("unchecked")
        Filter<String> f1 = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> f2 = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> f3 = (Filter<String>) Mockito.mock(Filter.class);

        // Define their behaviour
        Mockito.when(f1.decide(Mockito.anyString())).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(f2.decide(Mockito.anyString())).thenReturn(FilterReply.ACCEPT);
        Mockito.when(f3.decide(Mockito.anyString())).thenReturn(FilterReply.DENY); // should never be consulted

        // Add them in order
        attachable.addFilter(f1);
        attachable.addFilter(f2);
        attachable.addFilter(f3);

        // Invoke the method under test
        FilterReply decision = attachable.getFilterChainDecision("some event");

        // Verify that the chain stopped at the ACCEPT filter
        assertThat(decision, is(FilterReply.ACCEPT));
        Mockito.verify(f1).decide("some event");
        Mockito.verify(f2).decide("some event");
        Mockito.verify(f3, Mockito.never()).decide(Mockito.anyString());

        // -----------------------------------------------------------------
        // Scenario 2: all filters return NEUTRAL → overall NEUTRAL
        // -----------------------------------------------------------------
        FilterAttachableImpl<String> allNeutral = new FilterAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Filter<String> n1 = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> n2 = (Filter<String>) Mockito.mock(Filter.class);

        Mockito.when(n1.decide(Mockito.anyString())).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(n2.decide(Mockito.anyString())).thenReturn(FilterReply.NEUTRAL);

        allNeutral.addFilter(n1);
        allNeutral.addFilter(n2);

        FilterReply neutralDecision = allNeutral.getFilterChainDecision("another event");

        assertThat(neutralDecision, is(FilterReply.NEUTRAL));
        Mockito.verify(n1).decide("another event");
        Mockito.verify(n2).decide("another event");
    }
}
