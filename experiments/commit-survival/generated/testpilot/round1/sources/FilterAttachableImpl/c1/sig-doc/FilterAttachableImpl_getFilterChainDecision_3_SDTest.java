package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#getFilterChainDecision(Object)}.
 * The test covers three situations:
 * <ul>
 *   <li>the first filter returns {@code ACCEPT}</li>
 *   <li>the first filter returns {@code NEUTRAL} and the second returns {@code DENY}</li>
 *   <li>all filters return {@code NEUTRAL}</li>
 * </ul>
 */
public class FilterAttachableImpl_getFilterChainDecision_3_SDTest {

    @Test
    public void testGetFilterChainDecision() {
        String event = "sample-event";

        // -----------------------------------------------------------------
        // Scenario 1: first filter decides ACCEPT – should short‑circuit.
        // -----------------------------------------------------------------
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) Mockito.mock(Filter.class);

        Mockito.when(acceptFilter.decide(event)).thenReturn(FilterReply.ACCEPT);
        // This filter must never be consulted, but we define a return value anyway.
        Mockito.when(denyFilter.decide(event)).thenReturn(FilterReply.DENY);

        attachable.addFilter(acceptFilter);
        attachable.addFilter(denyFilter);

        assertEquals("Expected ACCEPT from the first filter",
                FilterReply.ACCEPT,
                attachable.getFilterChainDecision(event));

        // -----------------------------------------------------------------
        // Scenario 2: first filter NEUTRAL, second filter DENY – should return DENY.
        // -----------------------------------------------------------------
        attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<String> neutralFilter = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter2 = (Filter<String>) Mockito.mock(Filter.class);

        Mockito.when(neutralFilter.decide(event)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(denyFilter2.decide(event)).thenReturn(FilterReply.DENY);

        attachable.addFilter(neutralFilter);
        attachable.addFilter(denyFilter2);

        assertEquals("Expected DENY after a NEUTRAL followed by DENY",
                FilterReply.DENY,
                attachable.getFilterChainDecision(event));

        // -----------------------------------------------------------------
        // Scenario 3: all filters return NEUTRAL – should return NEUTRAL.
        // -----------------------------------------------------------------
        attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<String> neutralFilterA = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> neutralFilterB = (Filter<String>) Mockito.mock(Filter.class);

        Mockito.when(neutralFilterA.decide(event)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(neutralFilterB.decide(event)).thenReturn(FilterReply.NEUTRAL);

        attachable.addFilter(neutralFilterA);
        attachable.addFilter(neutralFilterB);

        assertEquals("Expected NEUTRAL when all filters are neutral",
                FilterReply.NEUTRAL,
                attachable.getFilterChainDecision(event));
    }
}
