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
        // ---------- Scenario 1: first filter neutral, second accepts ----------
        AppenderBase<String> appender1 = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for test
            }
        };
        @SuppressWarnings("unchecked")
        Filter<String> f1 = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> f2 = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(f1.decide("msg")).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(f2.decide("msg")).thenReturn(FilterReply.ACCEPT);
        appender1.addFilter(f1);
        appender1.addFilter(f2);
        assertEquals("Expected ACCEPT from second filter", FilterReply.ACCEPT,
                appender1.getFilterChainDecision("msg"));

        // ---------- Scenario 2: first filter denies, second would accept ----------
        AppenderBase<String> appender2 = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for test
            }
        };
        @SuppressWarnings("unchecked")
        Filter<String> f3 = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> f4 = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(f3.decide("msg2")).thenReturn(FilterReply.DENY);
        Mockito.when(f4.decide("msg2")).thenReturn(FilterReply.ACCEPT);
        appender2.addFilter(f3);
        appender2.addFilter(f4);
        assertEquals("Expected DENY from first filter", FilterReply.DENY,
                appender2.getFilterChainDecision("msg2"));

        // ---------- Scenario 3: no filters attached ----------
        AppenderBase<String> appender3 = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for test
            }
        };
        assertEquals("Expected NEUTRAL when no filters are present", FilterReply.NEUTRAL,
                appender3.getFilterChainDecision("msg3"));
    }
}
