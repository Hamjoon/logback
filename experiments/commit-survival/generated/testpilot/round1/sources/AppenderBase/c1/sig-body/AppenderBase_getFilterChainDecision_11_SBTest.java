package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link AppenderBase#getFilterChainDecision(Object)} method.
 * The method simply delegates to the internal {@code FilterAttachableImpl},
 * so the test verifies that delegation works correctly for various filter
 * configurations.
 */
public class AppenderBase_getFilterChainDecision_11_SBTest {

    @Test
    public void testGetFilterChainDecision() {
        // --------------------------------------------------------------------
        // Scenario 1: No filters attached → decision should be NEUTRAL
        // --------------------------------------------------------------------
        AppenderBase<String> appenderNoFilters = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op
            }
        };
        String event = "event-1";
        assertEquals("When no filters are present the decision must be NEUTRAL",
                FilterReply.NEUTRAL,
                appenderNoFilters.getFilterChainDecision(event));

        // --------------------------------------------------------------------
        // Scenario 2: A single filter that returns DENY → decision must be DENY
        // --------------------------------------------------------------------
        AppenderBase<String> appenderSingleDeny = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op
            }
        };
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(event)).thenReturn(FilterReply.DENY);
        appenderSingleDeny.addFilter(denyFilter);
        assertEquals("A DENY reply from the only filter must be propagated",
                FilterReply.DENY,
                appenderSingleDeny.getFilterChainDecision(event));

        // --------------------------------------------------------------------
        // Scenario 3: Two filters – first NEUTRAL, second ACCEPT → decision ACCEPT
        // --------------------------------------------------------------------
        AppenderBase<String> appenderTwoFilters = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op
            }
        };
        @SuppressWarnings("unchecked")
        Filter<String> neutralFilter = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(neutralFilter.decide(event)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(acceptFilter.decide(event)).thenReturn(FilterReply.ACCEPT);
        appenderTwoFilters.addFilter(neutralFilter);
        appenderTwoFilters.addFilter(acceptFilter);
        assertEquals("When the first filter is NEUTRAL and the second ACCEPT, the chain must return ACCEPT",
                FilterReply.ACCEPT,
                appenderTwoFilters.getFilterChainDecision(event));
    }
}
