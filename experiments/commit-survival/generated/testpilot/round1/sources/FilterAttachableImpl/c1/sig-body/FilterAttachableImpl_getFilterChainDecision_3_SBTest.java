package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class FilterAttachableImpl_getFilterChainDecision_3_SBTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testGetFilterChainDecision() {
        // -----------------------------------------------------------------
        // Scenario 1: first NEUTRAL, second DENY, third ACCEPT (should stop at DENY)
        // -----------------------------------------------------------------
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        Filter<String> f1 = mock(Filter.class);
        Filter<String> f2 = mock(Filter.class);
        Filter<String> f3 = mock(Filter.class);

        String event = "sample-event";

        when(f1.decide(event)).thenReturn(FilterReply.NEUTRAL);
        when(f2.decide(event)).thenReturn(FilterReply.DENY);
        when(f3.decide(event)).thenReturn(FilterReply.ACCEPT); // should never be invoked

        attachable.addFilter(f1);
        attachable.addFilter(f2);
        attachable.addFilter(f3);

        FilterReply decision = attachable.getFilterChainDecision(event);
        assertEquals("Decision should be DENY because the second filter denies", FilterReply.DENY, decision);

        // Verify that the third filter was never consulted
        verify(f3, never()).decide(any());

        // -----------------------------------------------------------------
        // Scenario 2: all filters return NEUTRAL → overall NEUTRAL
        // -----------------------------------------------------------------
        FilterAttachableImpl<String> attachableAllNeutral = new FilterAttachableImpl<>();

        Filter<String> n1 = mock(Filter.class);
        Filter<String> n2 = mock(Filter.class);

        when(n1.decide(event)).thenReturn(FilterReply.NEUTRAL);
        when(n2.decide(event)).thenReturn(FilterReply.NEUTRAL);

        attachableAllNeutral.addFilter(n1);
        attachableAllNeutral.addFilter(n2);

        FilterReply neutralDecision = attachableAllNeutral.getFilterChainDecision(event);
        assertEquals("Decision should be NEUTRAL when no filter makes a decision", FilterReply.NEUTRAL, neutralDecision);
    }
}
