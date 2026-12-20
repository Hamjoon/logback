package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderBase#getFilterChainDecision(Object)}.
 */
public class AppenderBase_getFilterChainDecision_11_STest {

    @Test
    public void testGetFilterChainDecision() {
        // --------------------------------------------------------------------
        // 1) No filters attached → should return NEUTRAL
        // --------------------------------------------------------------------
        AppenderBase<String> noFilterAppender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op
            }
        };
        assertEquals(FilterReply.NEUTRAL,
                noFilterAppender.getFilterChainDecision("event"));

        // --------------------------------------------------------------------
        // 2) Multiple filters, first non‑NEUTRAL decides the outcome
        // --------------------------------------------------------------------
        AppenderBase<String> multiFilterAppender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op
            }
        };

        @SuppressWarnings("unchecked")
        Filter<String> f1 = Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> f2 = Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> f3 = Mockito.mock(Filter.class);

        // f1 → NEUTRAL, f2 → NEUTRAL, f3 → ACCEPT
        Mockito.when(f1.decide("event")).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(f2.decide("event")).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(f3.decide("event")).thenReturn(FilterReply.ACCEPT);

        multiFilterAppender.addFilter(f1);
        multiFilterAppender.addFilter(f2);
        multiFilterAppender.addFilter(f3);

        FilterReply decision = multiFilterAppender.getFilterChainDecision("event");
        assertEquals(FilterReply.ACCEPT, decision);

        // verify that each filter was consulted in order
        Mockito.verify(f1).decide("event");
        Mockito.verify(f2).decide("event");
        Mockito.verify(f3).decide("event");

        // --------------------------------------------------------------------
        // 3) A filter returns DENY → later filters must NOT be consulted
        // --------------------------------------------------------------------
        AppenderBase<String> earlyDenyAppender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op
            }
        };

        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> laterFilter = Mockito.mock(Filter.class);

        Mockito.when(denyFilter.decide("event")).thenReturn(FilterReply.DENY);
        // laterFilter would return ACCEPT if it were called, but it must not be.
        Mockito.when(laterFilter.decide("event")).thenReturn(FilterReply.ACCEPT);

        earlyDenyAppender.addFilter(denyFilter);
        earlyDenyAppender.addFilter(laterFilter);

        FilterReply earlyDecision = earlyDenyAppender.getFilterChainDecision("event");
        assertEquals(FilterReply.DENY, earlyDecision);

        Mockito.verify(denyFilter).decide("event");
        Mockito.verify(laterFilter, Mockito.never()).decide(Mockito.anyString());
    }
}
