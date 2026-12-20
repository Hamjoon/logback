package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#getFilterChainDecision(Object)}.
 */
public class FilterAttachableImpl_getFilterChainDecision_3_STest {

    @Test
    public void testGetFilterChainDecision() {
        // --------------------------------------------------------------------
        // Scenario 1: a chain with three filters where the second returns ACCEPT.
        // The third filter must not be consulted.
        // --------------------------------------------------------------------
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Filter<String> f1 = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> f2 = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> f3 = (Filter<String>) Mockito.mock(Filter.class);

        Mockito.when(f1.decide(Mockito.anyString())).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(f2.decide(Mockito.anyString())).thenReturn(FilterReply.ACCEPT);
        Mockito.when(f3.decide(Mockito.anyString())).thenReturn(FilterReply.DENY); // should never be called

        attachable.addFilter(f1);
        attachable.addFilter(f2);
        attachable.addFilter(f3);

        String event = "sample-event";

        FilterReply decision = attachable.getFilterChainDecision(event);
        assertEquals("The chain should stop at the first non‑NEUTRAL reply (ACCEPT).",
                FilterReply.ACCEPT, decision);

        // Verify interaction order and that the third filter was never invoked.
        Mockito.verify(f1).decide(event);
        Mockito.verify(f2).decide(event);
        Mockito.verify(f3, Mockito.never()).decide(Mockito.anyString());

        // --------------------------------------------------------------------
        // Scenario 2: an empty filter chain must yield NEUTRAL.
        // --------------------------------------------------------------------
        FilterAttachableImpl<String> emptyAttachable = new FilterAttachableImpl<>();
        FilterReply emptyDecision = emptyAttachable.getFilterChainDecision(event);
        assertEquals("An empty filter chain should return NEUTRAL.", FilterReply.NEUTRAL, emptyDecision);
    }
}
