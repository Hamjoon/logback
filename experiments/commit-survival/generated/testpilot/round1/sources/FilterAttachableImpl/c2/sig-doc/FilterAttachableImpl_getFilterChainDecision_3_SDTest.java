package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#getFilterChainDecision(Object)}.
 */
public class FilterAttachableImpl_getFilterChainDecision_3_SDTest {

    @Test
    public void testGetFilterChainDecision() {
        // ----- Scenario 1: first non‑neutral filter decides -----
        // Mock three filters
        @SuppressWarnings("unchecked")
        Filter<Object> f1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> f2 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> f3 = (Filter<Object>) Mockito.mock(Filter.class);

        // Configure their decisions
        Mockito.when(f1.decide(Mockito.any())).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(f2.decide(Mockito.any())).thenReturn(FilterReply.ACCEPT);
        Mockito.when(f3.decide(Mockito.any())).thenReturn(FilterReply.DENY); // should never be called

        // Attach filters to the attachable
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(f1);
        attachable.addFilter(f2);
        attachable.addFilter(f3);

        Object event = new Object();

        // Invoke the method under test
        FilterReply decision = attachable.getFilterChainDecision(event);

        // Verify that the first non‑neutral decision (ACCEPT) is returned
        assertEquals(FilterReply.ACCEPT, decision);
        // Verify that the third filter was never consulted
        Mockito.verify(f3, Mockito.never()).decide(event);

        // ----- Scenario 2: all filters return NEUTRAL -----
        @SuppressWarnings("unchecked")
        Filter<Object> fAllNeutral = (Filter<Object>) Mockito.mock(Filter.class);
        Mockito.when(fAllNeutral.decide(Mockito.any())).thenReturn(FilterReply.NEUTRAL);

        FilterAttachableImpl<Object> attachableAllNeutral = new FilterAttachableImpl<>();
        attachableAllNeutral.addFilter(fAllNeutral);

        FilterReply decisionAllNeutral = attachableAllNeutral.getFilterChainDecision(event);
        assertEquals(FilterReply.NEUTRAL, decisionAllNeutral);
    }
}
