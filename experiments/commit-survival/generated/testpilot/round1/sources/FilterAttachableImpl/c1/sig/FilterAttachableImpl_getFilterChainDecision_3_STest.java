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
        // -----------------------------------------------------------------
        // Scenario 1: first filter returns ACCEPT → decision should be ACCEPT
        // -----------------------------------------------------------------
        FilterAttachableImpl<Object> attachableAccept = new FilterAttachableImpl<>();
        Object event = new Object();

        @SuppressWarnings("unchecked")
        Filter<Object> acceptFilter = (Filter<Object>) Mockito.mock(Filter.class);
        Mockito.when(acceptFilter.decide(event)).thenReturn(FilterReply.ACCEPT);
        attachableAccept.addFilter(acceptFilter);

        assertEquals("Decision should be ACCEPT when the first filter accepts",
                FilterReply.ACCEPT,
                attachableAccept.getFilterChainDecision(event));

        // -----------------------------------------------------------------
        // Scenario 2: first filter NEUTRAL, second DENY → decision should be DENY
        // -----------------------------------------------------------------
        FilterAttachableImpl<Object> attachableDeny = new FilterAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Filter<Object> neutralFilter = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> denyFilter = (Filter<Object>) Mockito.mock(Filter.class);

        Mockito.when(neutralFilter.decide(event)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(denyFilter.decide(event)).thenReturn(FilterReply.DENY);

        attachableDeny.addFilter(neutralFilter);
        attachableDeny.addFilter(denyFilter);

        assertEquals("Decision should be DENY when a later filter denies",
                FilterReply.DENY,
                attachableDeny.getFilterChainDecision(event));

        // -----------------------------------------------------------------
        // Scenario 3: all filters return NEUTRAL → decision should be NEUTRAL
        // -----------------------------------------------------------------
        FilterAttachableImpl<Object> attachableNeutral = new FilterAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Filter<Object> neutralOnly = (Filter<Object>) Mockito.mock(Filter.class);
        Mockito.when(neutralOnly.decide(event)).thenReturn(FilterReply.NEUTRAL);
        attachableNeutral.addFilter(neutralOnly);

        assertEquals("Decision should be NEUTRAL when no filter makes a definitive decision",
                FilterReply.NEUTRAL,
                attachableNeutral.getFilterChainDecision(event));

        // -----------------------------------------------------------------
        // Scenario 4: no filters attached → decision should be NEUTRAL
        // -----------------------------------------------------------------
        FilterAttachableImpl<Object> attachableEmpty = new FilterAttachableImpl<>();
        assertEquals("Decision should be NEUTRAL when there are no filters",
                FilterReply.NEUTRAL,
                attachableEmpty.getFilterChainDecision(event));
    }
}
