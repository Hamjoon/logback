package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderBase#getFilterChainDecision(Object)}.
 * The test verifies that the method correctly delegates to the internal
 * {@code FilterAttachableImpl} and respects the filter chain semantics:
 * <ul>
 *   <li>the first non‑NEUTRAL reply is returned</li>
 *   <li>if all filters are NEUTRAL (or no filters are present) the result is NEUTRAL</li>
 * </ul>
 */
public class AppenderBase_getFilterChainDecision_11_SBTest {

    // Minimal concrete AppenderBase implementation for testing.
    private static class StringAppender extends AppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No-op for this test.
        }
    }

    @Test
    public void testGetFilterChainDecision() {
        // --------------------------------------------------------------------
        // Scenario 1: first filter returns DENY → decision should be DENY
        // --------------------------------------------------------------------
        StringAppender appender1 = new StringAppender();
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(Mockito.anyString())).thenReturn(FilterReply.DENY);
        appender1.addFilter(denyFilter);
        // a second filter that would return ACCEPT (should never be consulted)
        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(acceptFilter.decide(Mockito.anyString())).thenReturn(FilterReply.ACCEPT);
        appender1.addFilter(acceptFilter);

        assertEquals("First filter DENY should short‑circuit the chain",
                FilterReply.DENY, appender1.getFilterChainDecision("event1"));

        // --------------------------------------------------------------------
        // Scenario 2: first filter NEUTRAL, second ACCEPT → decision should be ACCEPT
        // --------------------------------------------------------------------
        StringAppender appender2 = new StringAppender();
        @SuppressWarnings("unchecked")
        Filter<String> neutralFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(neutralFilter.decide(Mockito.anyString())).thenReturn(FilterReply.NEUTRAL);
        appender2.addFilter(neutralFilter);
        appender2.addFilter(acceptFilter); // reuse the ACCEPT mock from above

        assertEquals("Chain should continue after NEUTRAL and return ACCEPT",
                FilterReply.ACCEPT, appender2.getFilterChainDecision("event2"));

        // --------------------------------------------------------------------
        // Scenario 3: all filters NEUTRAL → decision should be NEUTRAL
        // --------------------------------------------------------------------
        StringAppender appender3 = new StringAppender();
        appender3.addFilter(neutralFilter);
        @SuppressWarnings("unchecked")
        Filter<String> anotherNeutral = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(anotherNeutral.decide(Mockito.anyString())).thenReturn(FilterReply.NEUTRAL);
        appender3.addFilter(anotherNeutral);

        assertEquals("All NEUTRAL filters should yield NEUTRAL decision",
                FilterReply.NEUTRAL, appender3.getFilterChainDecision("event3"));

        // --------------------------------------------------------------------
        // Scenario 4: no filters attached → decision should be NEUTRAL
        // --------------------------------------------------------------------
        StringAppender appender4 = new StringAppender();
        assertEquals("No filters should result in NEUTRAL decision",
                FilterReply.NEUTRAL, appender4.getFilterChainDecision("event4"));
    }
}
