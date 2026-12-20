package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link UnsynchronizedAppenderBase#getFilterChainDecision(Object)}.
 */
public class UnsynchronizedAppenderBase_getFilterChainDecision_11_STest {

    /**
     * Verifies that the filter chain decision follows the first non‑neutral reply
     * and that a completely neutral chain yields {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testGetFilterChainDecision() {
        // --------------------------------------------------------------------
        // Helper concrete appender (UnsynchronizedAppenderBase is abstract)
        // --------------------------------------------------------------------
        class StringAppender extends UnsynchronizedAppenderBase<String> {
            @Override
            protected void append(String eventObject) {
                // no‑op for the purpose of this test
            }
        }

        // --------------------------------------------------------------------
        // Scenario 1: first NEUTRAL, second ACCEPT, third DENY (should stop at ACCEPT)
        // --------------------------------------------------------------------
        StringAppender appender1 = new StringAppender();

        @SuppressWarnings("unchecked")
        Filter<String> f1 = Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> f2 = Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> f3 = Mockito.mock(Filter.class);

        // configure the mock behaviour
        Mockito.when(f1.decide(Mockito.anyString())).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(f2.decide(Mockito.anyString())).thenReturn(FilterReply.ACCEPT);
        Mockito.when(f3.decide(Mockito.anyString())).thenReturn(FilterReply.DENY);

        // attach filters in order
        appender1.addFilter(f1);
        appender1.addFilter(f2);
        appender1.addFilter(f3);

        // invoke the method under test
        FilterReply decision1 = appender1.getFilterChainDecision("event-1");

        // verify that the decision is ACCEPT and that the third filter was never consulted
        assertThat(decision1, is(FilterReply.ACCEPT));
        Mockito.verify(f3, Mockito.never()).decide(Mockito.anyString());

        // --------------------------------------------------------------------
        // Scenario 2: all filters return NEUTRAL → overall decision must be NEUTRAL
        // --------------------------------------------------------------------
        StringAppender appender2 = new StringAppender();

        @SuppressWarnings("unchecked")
        Filter<String> n1 = Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> n2 = Mockito.mock(Filter.class);

        Mockito.when(n1.decide(Mockito.anyString())).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(n2.decide(Mockito.anyString())).thenReturn(FilterReply.NEUTRAL);

        appender2.addFilter(n1);
        appender2.addFilter(n2);

        FilterReply decision2 = appender2.getFilterChainDecision("event-2");

        assertThat(decision2, is(FilterReply.NEUTRAL));
    }
}
