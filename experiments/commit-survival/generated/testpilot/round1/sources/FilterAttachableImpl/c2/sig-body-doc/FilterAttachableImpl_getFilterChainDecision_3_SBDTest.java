package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class FilterAttachableImpl_getFilterChainDecision_3_SBDTest {

    @Test
    public void testGetFilterChainDecision() {
        // -----------------------------------------------------------------
        // Scenario 1: first NEUTRAL, second ACCEPT, third DENY (should not be consulted)
        // -----------------------------------------------------------------
        Object event = new Object();

        @SuppressWarnings("unchecked")
        Filter<Object> f1 = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> f2 = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> f3 = mock(Filter.class);

        when(f1.decide(event)).thenReturn(FilterReply.NEUTRAL);
        when(f2.decide(event)).thenReturn(FilterReply.ACCEPT);
        // f3.decide should never be called, but we can leave it unstubbed

        FilterAttachableImpl<Object> attachable1 = new FilterAttachableImpl<>();
        attachable1.addFilter(f1);
        attachable1.addFilter(f2);
        attachable1.addFilter(f3);

        FilterReply decision1 = attachable1.getFilterChainDecision(event);
        assertThat(decision1, is(FilterReply.ACCEPT));

        // verify that the third filter was never consulted
        verify(f3, never()).decide(event);

        // -----------------------------------------------------------------
        // Scenario 2: all filters return NEUTRAL → overall NEUTRAL
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Filter<Object> f4 = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> f5 = mock(Filter.class);

        when(f4.decide(event)).thenReturn(FilterReply.NEUTRAL);
        when(f5.decide(event)).thenReturn(FilterReply.NEUTRAL);

        FilterAttachableImpl<Object> attachable2 = new FilterAttachableImpl<>();
        attachable2.addFilter(f4);
        attachable2.addFilter(f5);

        FilterReply decision2 = attachable2.getFilterChainDecision(event);
        assertThat(decision2, is(FilterReply.NEUTRAL));

        // -----------------------------------------------------------------
        // Scenario 3: first filter DENY, second ACCEPT (second must not be called)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Filter<Object> f6 = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> f7 = mock(Filter.class);

        when(f6.decide(event)).thenReturn(FilterReply.DENY);
        // f7.decide should never be called

        FilterAttachableImpl<Object> attachable3 = new FilterAttachableImpl<>();
        attachable3.addFilter(f6);
        attachable3.addFilter(f7);

        FilterReply decision3 = attachable3.getFilterChainDecision(event);
        assertThat(decision3, is(FilterReply.DENY));

        verify(f7, never()).decide(event);
    }
}
