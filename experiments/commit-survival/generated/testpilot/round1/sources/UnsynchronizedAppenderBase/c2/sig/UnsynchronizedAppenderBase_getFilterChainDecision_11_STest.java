package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link UnsynchronizedAppenderBase#getFilterChainDecision(Object)}.
 */
public class UnsynchronizedAppenderBase_getFilterChainDecision_11_STest {

    @Test
    public void testGetFilterChainDecision() {
        // ---------- Scenario 1: ACCEPT overrides later DENY ----------
        UnsynchronizedAppenderBase<String> appenderAccept = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for test
            }
        };

        // first filter: NEUTRAL
        @SuppressWarnings("unchecked")
        Filter<String> neutralFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(neutralFilter.decide(Mockito.anyString())).thenReturn(FilterReply.NEUTRAL);

        // second filter: ACCEPT (should stop the chain)
        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(acceptFilter.decide(Mockito.anyString())).thenReturn(FilterReply.ACCEPT);

        // third filter: DENY (must not be consulted)
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(Mockito.anyString())).thenReturn(FilterReply.DENY);

        appenderAccept.addFilter(neutralFilter);
        appenderAccept.addFilter(acceptFilter);
        appenderAccept.addFilter(denyFilter);

        assertEquals("First ACCEPT should win", FilterReply.ACCEPT,
                appenderAccept.getFilterChainDecision("event1"));

        // ---------- Scenario 2: All NEUTRAL results in NEUTRAL ----------
        UnsynchronizedAppenderBase<String> appenderNeutral = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for test
            }
        };

        @SuppressWarnings("unchecked")
        Filter<String> onlyNeutral = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(onlyNeutral.decide(Mockito.anyString())).thenReturn(FilterReply.NEUTRAL);

        appenderNeutral.addFilter(onlyNeutral);

        assertEquals("All NEUTRAL should yield NEUTRAL", FilterReply.NEUTRAL,
                appenderNeutral.getFilterChainDecision("event2"));

        // ---------- Scenario 3: First DENY short‑circuits the chain ----------
        UnsynchronizedAppenderBase<String> appenderDeny = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for test
            }
        };

        @SuppressWarnings("unchecked")
        Filter<String> firstDeny = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(firstDeny.decide(Mockito.anyString())).thenReturn(FilterReply.DENY);

        // a second filter that would return ACCEPT if reached
        @SuppressWarnings("unchecked")
        Filter<String> laterAccept = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(laterAccept.decide(Mockito.anyString())).thenReturn(FilterReply.ACCEPT);

        appenderDeny.addFilter(firstDeny);
        appenderDeny.addFilter(laterAccept);

        assertEquals("First DENY should win", FilterReply.DENY,
                appenderDeny.getFilterChainDecision("event3"));
    }
}
