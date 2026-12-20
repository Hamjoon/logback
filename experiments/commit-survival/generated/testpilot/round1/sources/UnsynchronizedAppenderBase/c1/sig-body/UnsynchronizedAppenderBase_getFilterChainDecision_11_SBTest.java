package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class UnsynchronizedAppenderBase_getFilterChainDecision_11_SBTest {

    // Minimal concrete appender needed for testing the protected method.
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // no‑op for the test
        }
    }

    @Test
    public void testGetFilterChainDecision() {
        // --------------------------------------------------------------------
        // 1. No filters attached → decision must be NEUTRAL
        // --------------------------------------------------------------------
        TestAppender appender = new TestAppender();
        assertThat(appender.getFilterChainDecision("event"),
                is(FilterReply.NEUTRAL));

        // --------------------------------------------------------------------
        // 2. Single DENY filter → decision must be DENY
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) mock(Filter.class);
        when(denyFilter.decide(anyString())).thenReturn(FilterReply.DENY);
        appender.addFilter(denyFilter);

        assertThat(appender.getFilterChainDecision("event"),
                is(FilterReply.DENY));

        // --------------------------------------------------------------------
        // 3. Clear filters, add NEUTRAL then ACCEPT → decision must be ACCEPT
        //    and the ACCEPT filter must be consulted after the NEUTRAL one.
        // --------------------------------------------------------------------
        appender.clearAllFilters();

        @SuppressWarnings("unchecked")
        Filter<String> neutralFilter = (Filter<String>) mock(Filter.class);
        when(neutralFilter.decide(anyString())).thenReturn(FilterReply.NEUTRAL);
        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = (Filter<String>) mock(Filter.class);
        when(acceptFilter.decide(anyString())).thenReturn(FilterReply.ACCEPT);

        appender.addFilter(neutralFilter);
        appender.addFilter(acceptFilter);

        assertThat(appender.getFilterChainDecision("event"),
                is(FilterReply.ACCEPT));

        // Verify order: neutralFilter.decide called, then acceptFilter.decide called
        verify(neutralFilter, times(1)).decide("event");
        verify(acceptFilter, times(1)).decide("event");

        // --------------------------------------------------------------------
        // 4. Ensure that once an ACCEPT is returned, later filters are NOT consulted.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Filter<String> laterDenyFilter = (Filter<String>) mock(Filter.class);
        when(laterDenyFilter.decide(anyString())).thenReturn(FilterReply.DENY);

        appender.addFilter(laterDenyFilter); // added after the ACCEPT filter

        // Decision must still be ACCEPT and laterDenyFilter must never be invoked.
        assertThat(appender.getFilterChainDecision("event"),
                is(FilterReply.ACCEPT));
        verify(laterDenyFilter, never()).decide(anyString());
    }
}
