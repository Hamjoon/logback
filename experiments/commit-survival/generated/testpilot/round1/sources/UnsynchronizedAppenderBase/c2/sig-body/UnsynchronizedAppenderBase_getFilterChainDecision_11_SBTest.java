package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Tests for {@link UnsynchronizedAppenderBase#getFilterChainDecision(Object)}.
 */
public class UnsynchronizedAppenderBase_getFilterChainDecision_11_SBTest {

    // Minimal concrete appender needed for testing the protected filter chain logic.
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No-op – not needed for filter‑chain tests.
        }
    }

    @Test
    public void testGetFilterChainDecision() {
        // 1. No filters attached → decision should be NEUTRAL.
        TestAppender appenderNoFilters = new TestAppender();
        assertEquals(FilterReply.NEUTRAL,
                appenderNoFilters.getFilterChainDecision("event"));

        // 2. Single filter that returns DENY → decision should be DENY.
        Filter<String> denyFilter = Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(Mockito.anyString()))
               .thenReturn(FilterReply.DENY);
        TestAppender appenderDeny = new TestAppender();
        appenderDeny.addFilter(denyFilter);
        assertEquals(FilterReply.DENY,
                appenderDeny.getFilterChainDecision("event"));

        // 3. Two filters: first NEUTRAL, second ACCEPT → decision should be ACCEPT.
        Filter<String> neutralFilter = Mockito.mock(Filter.class);
        Mockito.when(neutralFilter.decide(Mockito.anyString()))
               .thenReturn(FilterReply.NEUTRAL);
        Filter<String> acceptFilter = Mockito.mock(Filter.class);
        Mockito.when(acceptFilter.decide(Mockito.anyString()))
               .thenReturn(FilterReply.ACCEPT);
        TestAppender appenderMixed = new TestAppender();
        appenderMixed.addFilter(neutralFilter);
        appenderMixed.addFilter(acceptFilter);
        assertEquals(FilterReply.ACCEPT,
                appenderMixed.getFilterChainDecision("event"));
    }
}
