package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class FilterAttachableImpl_getFilterChainDecision_3_SBDTest {

    @Test
    public void testGetFilterChainDecision() {
        // --------------------------------------------------------------------
        // Scenario 1: first NEUTRAL, second ACCEPT, third DENY (should not be called)
        // --------------------------------------------------------------------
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
        // f3 is not stubbed because it must never be invoked

        attachable.addFilter(f1);
        attachable.addFilter(f2);
        attachable.addFilter(f3);

        FilterReply decision = attachable.getFilterChainDecision(event);
        assertThat(decision, is(FilterReply.ACCEPT));

        // verify invocation counts
        verify(f1, times(1)).decide(event);
        verify(f2, times(1)).decide(event);
        verify(f3, never()).decide(event);

        // --------------------------------------------------------------------
        // Scenario 2: all filters return NEUTRAL → overall decision should be NEUTRAL
        // --------------------------------------------------------------------
        FilterAttachableImpl<Object> attachableAllNeutral = new FilterAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Filter<Object> n1 = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> n2 = mock(Filter.class);

        when(n1.decide(event)).thenReturn(FilterReply.NEUTRAL);
        when(n2.decide(event)).thenReturn(FilterReply.NEUTRAL);

        attachableAllNeutral.addFilter(n1);
        attachableAllNeutral.addFilter(n2);

        FilterReply neutralDecision = attachableAllNeutral.getFilterChainDecision(event);
        assertThat(neutralDecision, is(FilterReply.NEUTRAL));

        verify(n1, times(1)).decide(event);
        verify(n2, times(1)).decide(event);
    }
}
