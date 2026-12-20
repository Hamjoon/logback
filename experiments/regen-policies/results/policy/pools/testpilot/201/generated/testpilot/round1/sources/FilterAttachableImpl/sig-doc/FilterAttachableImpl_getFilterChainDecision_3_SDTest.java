package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class FilterAttachableImpl_getFilterChainDecision_3_SDTest {

    @Test
    public void testGetFilterChainDecision() {
        // -----------------------------------------------------------------
        // Scenario 1: first non‑neutral decision is ACCEPT, later filters must
        // not be consulted.
        // -----------------------------------------------------------------
        String event = "test-event";

        // create the attachable object
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // mock three filters
        @SuppressWarnings("unchecked")
        Filter<String> f1 = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> f2 = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> f3 = mock(Filter.class);

        // stub their decide() behaviour
        when(f1.decide(event)).thenReturn(FilterReply.NEUTRAL);
        when(f2.decide(event)).thenReturn(FilterReply.ACCEPT);
        // f3 should never be called, but we stub it anyway
        when(f3.decide(event)).thenReturn(FilterReply.DENY);

        // attach filters in order
        attachable.addFilter(f1);
        attachable.addFilter(f2);
        attachable.addFilter(f3);

        // invoke the method under test
        FilterReply result = attachable.getFilterChainDecision(event);

        // verify the result is the first non‑neutral decision (ACCEPT)
        assertEquals(FilterReply.ACCEPT, result);

        // verify interaction order: f1 and f2 are called, f3 is not
        verify(f1, times(1)).decide(event);
        verify(f2, times(1)).decide(event);
        verify(f3, never()).decide(event);

        // -----------------------------------------------------------------
        // Scenario 2: all filters return NEUTRAL → overall decision is NEUTRAL
        // -----------------------------------------------------------------
        FilterAttachableImpl<String> attachableAllNeutral = new FilterAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Filter<String> f4 = mock(Filter.class);
        when(f4.decide(event)).thenReturn(FilterReply.NEUTRAL);
        attachableAllNeutral.addFilter(f4);

        FilterReply resultAllNeutral = attachableAllNeutral.getFilterChainDecision(event);
        assertEquals(FilterReply.NEUTRAL, resultAllNeutral);
        verify(f4, times(1)).decide(event);
    }
}
