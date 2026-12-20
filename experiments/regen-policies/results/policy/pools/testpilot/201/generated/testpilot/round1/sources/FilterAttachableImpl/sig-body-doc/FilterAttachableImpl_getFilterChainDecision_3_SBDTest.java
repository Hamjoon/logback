package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#getFilterChainDecision(Object)}.
 */
public class FilterAttachableImpl_getFilterChainDecision_3_SBDTest {

    @Test
    public void testGetFilterChainDecision() {
        // -----------------------------------------------------------------
        // Scenario 1: first filter returns ACCEPT → decision must be ACCEPT
        // -----------------------------------------------------------------
        FilterAttachableImpl<Object> attachableAccept = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<Object> acceptFilter = (Filter<Object>) Mockito.mock(Filter.class);
        Mockito.when(acceptFilter.decide(Mockito.any())).thenReturn(FilterReply.ACCEPT);
        attachableAccept.addFilter(acceptFilter);

        assertEquals("Decision should be ACCEPT when the first filter accepts",
                FilterReply.ACCEPT,
                attachableAccept.getFilterChainDecision(new Object()));

        // -----------------------------------------------------------------
        // Scenario 2: first filter NEUTRAL, second DENY → decision must be DENY
        // -----------------------------------------------------------------
        FilterAttachableImpl<Object> attachableDeny = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<Object> neutralFilter = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> denyFilter = (Filter<Object>) Mockito.mock(Filter.class);
        Mockito.when(neutralFilter.decide(Mockito.any())).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(denyFilter.decide(Mockito.any())).thenReturn(FilterReply.DENY);
        attachableDeny.addFilter(neutralFilter);
        attachableDeny.addFilter(denyFilter);

        assertEquals("Decision should be DENY when a later filter denies",
                FilterReply.DENY,
                attachableDeny.getFilterChainDecision(new Object()));

        // -----------------------------------------------------------------
        // Scenario 3: all filters return NEUTRAL → decision must be NEUTRAL
        // -----------------------------------------------------------------
        FilterAttachableImpl<Object> attachableNeutral = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<Object> neutralFilter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> neutralFilter2 = (Filter<Object>) Mockito.mock(Filter.class);
        Mockito.when(neutralFilter1.decide(Mockito.any())).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(neutralFilter2.decide(Mockito.any())).thenReturn(FilterReply.NEUTRAL);
        attachableNeutral.addFilter(neutralFilter1);
        attachableNeutral.addFilter(neutralFilter2);

        assertEquals("Decision should be NEUTRAL when no filter makes a decision",
                FilterReply.NEUTRAL,
                attachableNeutral.getFilterChainDecision(new Object()));
    }
}
