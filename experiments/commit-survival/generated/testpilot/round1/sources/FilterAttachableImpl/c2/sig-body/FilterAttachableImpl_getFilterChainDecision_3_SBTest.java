package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#getFilterChainDecision(Object)}.
 */
public class FilterAttachableImpl_getFilterChainDecision_3_SBTest {

    @Test
    public void testGetFilterChainDecision() {
        // dummy event
        Object event = new Object();

        // -----------------------------------------------------------------
        // 1. No filters attached -> should return NEUTRAL
        // -----------------------------------------------------------------
        FilterAttachableImpl<Object> noFilter = new FilterAttachableImpl<>();
        assertThat(noFilter.getFilterChainDecision(event), is(FilterReply.NEUTRAL));

        // -----------------------------------------------------------------
        // 2. First filter returns DENY -> should return DENY immediately
        // -----------------------------------------------------------------
        Filter<Object> denyFilter = Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(event)).thenReturn(FilterReply.DENY);

        Filter<Object> neutralFilter = Mockito.mock(Filter.class);
        // this filter should never be consulted
        Mockito.when(neutralFilter.decide(event)).thenReturn(FilterReply.NEUTRAL);

        FilterAttachableImpl<Object> denyChain = new FilterAttachableImpl<>();
        denyChain.addFilter(denyFilter);
        denyChain.addFilter(neutralFilter); // added to ensure short‑circuiting
        assertThat(denyChain.getFilterChainDecision(event), is(FilterReply.DENY));
        // verify that the second filter was never invoked
        Mockito.verify(neutralFilter, Mockito.never()).decide(event);

        // -----------------------------------------------------------------
        // 3. First filter NEUTRAL, second ACCEPT -> should return ACCEPT
        // -----------------------------------------------------------------
        Filter<Object> firstNeutral = Mockito.mock(Filter.class);
        Mockito.when(firstNeutral.decide(event)).thenReturn(FilterReply.NEUTRAL);

        Filter<Object> acceptFilter = Mockito.mock(Filter.class);
        Mockito.when(acceptFilter.decide(event)).thenReturn(FilterReply.ACCEPT);

        FilterAttachableImpl<Object> acceptChain = new FilterAttachableImpl<>();
        acceptChain.addFilter(firstNeutral);
        acceptChain.addFilter(acceptFilter);
        assertThat(acceptChain.getFilterChainDecision(event), is(FilterReply.ACCEPT));

        // -----------------------------------------------------------------
        // 4. All filters return NEUTRAL -> should fall back to NEUTRAL
        // -----------------------------------------------------------------
        Filter<Object> neutral1 = Mockito.mock(Filter.class);
        Filter<Object> neutral2 = Mockito.mock(Filter.class);
        Mockito.when(neutral1.decide(event)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(neutral2.decide(event)).thenReturn(FilterReply.NEUTRAL);

        FilterAttachableImpl<Object> allNeutral = new FilterAttachableImpl<>();
        allNeutral.addFilter(neutral1);
        allNeutral.addFilter(neutral2);
        assertThat(allNeutral.getFilterChainDecision(event), is(FilterReply.NEUTRAL));
    }
}
