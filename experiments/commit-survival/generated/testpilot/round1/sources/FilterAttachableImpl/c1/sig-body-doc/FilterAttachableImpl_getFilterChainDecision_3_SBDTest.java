package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class FilterAttachableImpl_getFilterChainDecision_3_SBDTest {

    @Test
    public void testGetFilterChainDecision() {
        // common event instance
        Object event = new Object();

        // -------------------------------------------------
        // Scenario 1: first non‑neutral decision is ACCEPT
        // -------------------------------------------------
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Filter<Object> f1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> f2 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> f3 = (Filter<Object>) Mockito.mock(Filter.class);

        Mockito.when(f1.decide(event)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(f2.decide(event)).thenReturn(FilterReply.ACCEPT);
        // f3 is not stubbed – it should never be invoked

        attachable.addFilter(f1);
        attachable.addFilter(f2);
        attachable.addFilter(f3);

        assertEquals(FilterReply.ACCEPT, attachable.getFilterChainDecision(event));
        Mockito.verify(f3, Mockito.never()).decide(event);

        // -------------------------------------------------
        // Scenario 2: first non‑neutral decision is DENY
        // -------------------------------------------------
        attachable.clearAllFilters();

        @SuppressWarnings("unchecked")
        Filter<Object> d1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> d2 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> d3 = (Filter<Object>) Mockito.mock(Filter.class);

        Mockito.when(d1.decide(event)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(d2.decide(event)).thenReturn(FilterReply.DENY);
        // d3 should not be called

        attachable.addFilter(d1);
        attachable.addFilter(d2);
        attachable.addFilter(d3);

        assertEquals(FilterReply.DENY, attachable.getFilterChainDecision(event));
        Mockito.verify(d3, Mockito.never()).decide(event);

        // -------------------------------------------------
        // Scenario 3: all filters return NEUTRAL → result NEUTRAL
        // -------------------------------------------------
        attachable.clearAllFilters();

        @SuppressWarnings("unchecked")
        Filter<Object> n1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> n2 = (Filter<Object>) Mockito.mock(Filter.class);

        Mockito.when(n1.decide(event)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(n2.decide(event)).thenReturn(FilterReply.NEUTRAL);

        attachable.addFilter(n1);
        attachable.addFilter(n2);

        assertEquals(FilterReply.NEUTRAL, attachable.getFilterChainDecision(event));
    }
}
