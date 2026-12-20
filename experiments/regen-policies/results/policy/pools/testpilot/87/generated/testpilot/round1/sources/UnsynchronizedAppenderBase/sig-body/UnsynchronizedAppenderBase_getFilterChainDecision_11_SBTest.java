package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests the {@link UnsynchronizedAppenderBase#getFilterChainDecision(Object)} method.
 * The method simply delegates to the internal {@link FilterAttachableImpl} and
 * therefore the test verifies that the delegation works correctly with a chain
 * of filters.
 */
public class UnsynchronizedAppenderBase_getFilterChainDecision_11_SBTest {

    @Test
    public void testGetFilterChainDecision() {
        // ----- first scenario: NEUTRAL followed by ACCEPT -> result should be ACCEPT -----
        UnsynchronizedAppenderBase<String> appender1 = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for this test
            }
        };

        @SuppressWarnings("unchecked")
        Filter<String> filterA = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> filterB = (Filter<String>) Mockito.mock(Filter.class);

        // first filter returns NEUTRAL, second returns ACCEPT
        Mockito.when(filterA.decide(Mockito.anyString())).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(filterB.decide(Mockito.anyString())).thenReturn(FilterReply.ACCEPT);

        appender1.addFilter(filterA);
        appender1.addFilter(filterB);

        FilterReply decision1 = appender1.getFilterChainDecision("event");
        assertThat(decision1, is(FilterReply.ACCEPT));

        // ----- second scenario: first filter DENY -> result should be DENY (chain stops) -----
        UnsynchronizedAppenderBase<String> appender2 = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for this test
            }
        };

        @SuppressWarnings("unchecked")
        Filter<String> filterC = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> filterD = (Filter<String>) Mockito.mock(Filter.class);

        // first filter returns DENY, second would return ACCEPT but must be ignored
        Mockito.when(filterC.decide(Mockito.anyString())).thenReturn(FilterReply.DENY);
        Mockito.when(filterD.decide(Mockito.anyString())).thenReturn(FilterReply.ACCEPT);

        appender2.addFilter(filterC);
        appender2.addFilter(filterD);

        FilterReply decision2 = appender2.getFilterChainDecision("event");
        assertThat(decision2, is(FilterReply.DENY));
    }
}
