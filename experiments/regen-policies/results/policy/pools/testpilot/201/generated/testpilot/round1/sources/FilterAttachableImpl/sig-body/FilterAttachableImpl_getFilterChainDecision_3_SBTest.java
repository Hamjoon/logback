package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

public class FilterAttachableImpl_getFilterChainDecision_3_SBTest {

    @Test
    public void testGetFilterChainDecision() {
        // dummy event
        Object event = new Object();

        // 1) No filters -> NEUTRAL
        FilterAttachableImpl<Object> noFilter = new FilterAttachableImpl<>();
        assertThat(noFilter.getFilterChainDecision(event), is(FilterReply.NEUTRAL));

        // 2) First filter DENY, second ACCEPT (should not be consulted)
        FilterAttachableImpl<Object> denyFirst = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<Object> denyFilter = mock(Filter.class);
        when(denyFilter.decide(event)).thenReturn(FilterReply.DENY);
        @SuppressWarnings("unchecked")
        Filter<Object> acceptFilter = mock(Filter.class);
        when(acceptFilter.decide(event)).thenReturn(FilterReply.ACCEPT); // should never be called
        denyFirst.addFilter(denyFilter);
        denyFirst.addFilter(acceptFilter);

        assertThat(denyFirst.getFilterChainDecision(event), is(FilterReply.DENY));
        // verify that the second filter was never consulted
        verify(acceptFilter, never()).decide(event);
        verify(denyFilter, times(1)).decide(event);

        // 3) First filter NEUTRAL, second ACCEPT -> ACCEPT
        FilterAttachableImpl<Object> neutralThenAccept = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<Object> neutralFilter = mock(Filter.class);
        when(neutralFilter.decide(event)).thenReturn(FilterReply.NEUTRAL);
        @SuppressWarnings("unchecked")
        Filter<Object> secondAcceptFilter = mock(Filter.class);
        when(secondAcceptFilter.decide(event)).thenReturn(FilterReply.ACCEPT);
        neutralThenAccept.addFilter(neutralFilter);
        neutralThenAccept.addFilter(secondAcceptFilter);

        assertThat(neutralThenAccept.getFilterChainDecision(event), is(FilterReply.ACCEPT));
        // both filters should have been consulted exactly once
        verify(neutralFilter, times(1)).decide(event);
        verify(secondAcceptFilter, times(1)).decide(event);
    }
}
