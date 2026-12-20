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
public class AppenderBase_getFilterChainDecision_11_SBTest {

    @Test
    public void testGetFilterChainDecision() {
        // --------------------------------------------------------------------
        // Scenario 1: No filters attached → decision must be NEUTRAL
        // --------------------------------------------------------------------
        AppenderBase<String> appenderNoFilters = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for test
            }
        };
        String event = "sample-event";
        assertEquals("When no filters are attached the decision should be NEUTRAL",
                FilterReply.NEUTRAL,
                appenderNoFilters.getFilterChainDecision(event));

        // --------------------------------------------------------------------
        // Scenario 2: Multiple filters – first returns DENY, second returns ACCEPT
        // Expected result is DENY because the chain stops at the first decisive reply.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = (Filter<String>) Mockito.mock(Filter.class);

        Mockito.when(denyFilter.decide(event)).thenReturn(FilterReply.DENY);
        Mockito.when(acceptFilter.decide(event)).thenReturn(FilterReply.ACCEPT);

        AppenderBase<String> appenderWithFilters = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for test
            }
        };
        // Order matters: denyFilter is added first.
        appenderWithFilters.addFilter(denyFilter);
        appenderWithFilters.addFilter(acceptFilter);

        assertEquals("The filter chain should stop at the first DENY reply",
                FilterReply.DENY,
                appenderWithFilters.getFilterChainDecision(event));

        // Verify that the second filter was never consulted.
        Mockito.verify(acceptFilter, Mockito.never()).decide(Mockito.anyString());
    }
}
