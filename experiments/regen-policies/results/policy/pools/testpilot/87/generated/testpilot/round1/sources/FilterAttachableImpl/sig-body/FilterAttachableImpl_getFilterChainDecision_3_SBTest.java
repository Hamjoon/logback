package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class FilterAttachableImpl_getFilterChainDecision_3_SBTest {

    @Test
    public void testGetFilterChainDecision() {
        // -----------------------------------------------------------------
        // Scenario 1 – first non‑NEUTRAL decision is ACCEPT
        // -----------------------------------------------------------------
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Filter<Object> f1 = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> f2 = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> f3 = mock(Filter.class);

        Object event = new Object();

        when(f1.decide(event)).thenReturn(FilterReply.NEUTRAL);
        when(f2.decide(event)).thenReturn(FilterReply.ACCEPT);
        // f3 should never be consulted because f2 already gave a final decision
        when(f3.decide(event)).thenReturn(FilterReply.DENY);

        attachable.addFilter(f1);
        attachable.addFilter(f2);
        attachable.addFilter(f3);

        FilterReply decision = attachable.getFilterChainDecision(event);
        assertThat(decision, is(FilterReply.ACCEPT));
        verify(f3, never()).decide(event);

        // -----------------------------------------------------------------
        // Scenario 2 – first non‑NEUTRAL decision is DENY (subsequent filters ignored)
        // -----------------------------------------------------------------
        attachable.clearAllFilters();

        @SuppressWarnings("unchecked")
        Filter<Object> d1 = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> d2 = mock(Filter.class);

        when(d1.decide(event)).thenReturn(FilterReply.DENY);
        when(d2.decide(event)).thenReturn(FilterReply.ACCEPT); // should not be called

        attachable.addFilter(d1);
        attachable.addFilter(d2);

        decision = attachable.getFilterChainDecision(event);
        assertThat(decision, is(FilterReply.DENY));
        verify(d2, never()).decide(event);

        // -----------------------------------------------------------------
        // Scenario 3 – all filters return NEUTRAL → overall decision is NEUTRAL
        // -----------------------------------------------------------------
        attachable.clearAllFilters();

        @SuppressWarnings("unchecked")
        Filter<Object> n1 = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> n2 = mock(Filter.class);

        when(n1.decide(event)).thenReturn(FilterReply.NEUTRAL);
        when(n2.decide(event)).thenReturn(FilterReply.NEUTRAL);

        attachable.addFilter(n1);
        attachable.addFilter(n2);

        decision = attachable.getFilterChainDecision(event);
        assertThat(decision, is(FilterReply.NEUTRAL));
    }
}
