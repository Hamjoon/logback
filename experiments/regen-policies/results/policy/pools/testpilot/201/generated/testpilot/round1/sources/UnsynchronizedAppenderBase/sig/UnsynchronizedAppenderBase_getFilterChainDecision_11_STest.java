package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link UnsynchronizedAppenderBase#getFilterChainDecision(Object)}.
 */
public class UnsynchronizedAppenderBase_getFilterChainDecision_11_STest {

    @Test
    public void testGetFilterChainDecision() {
        // --------------------------------------------------------------------
        // 1) No filters attached → decision must be NEUTRAL
        // --------------------------------------------------------------------
        UnsynchronizedAppenderBase<String> appenderNoFilters = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for test
            }
        };
        assertThat(appenderNoFilters.getFilterChainDecision("event"),
                is(FilterReply.NEUTRAL));

        // --------------------------------------------------------------------
        // 2) Multiple filters: NEUTRAL then ACCEPT → decision must be ACCEPT
        // --------------------------------------------------------------------
        UnsynchronizedAppenderBase<String> appenderAccept = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for test
            }
        };
        @SuppressWarnings("unchecked")
        Filter<String> neutralFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(neutralFilter.decide(Mockito.anyString()))
                .thenReturn(FilterReply.NEUTRAL);
        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(acceptFilter.decide(Mockito.anyString()))
                .thenReturn(FilterReply.ACCEPT);
        appenderAccept.addFilter(neutralFilter);
        appenderAccept.addFilter(acceptFilter);
        assertThat(appenderAccept.getFilterChainDecision("event"),
                is(FilterReply.ACCEPT));

        // --------------------------------------------------------------------
        // 3) Multiple filters: DENY appears before ACCEPT → decision must be DENY
        // --------------------------------------------------------------------
        UnsynchronizedAppenderBase<String> appenderDeny = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for test
            }
        };
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(Mockito.anyString()))
                .thenReturn(FilterReply.DENY);
        @SuppressWarnings("unchecked")
        Filter<String> laterAcceptFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(laterAcceptFilter.decide(Mockito.anyString()))
                .thenReturn(FilterReply.ACCEPT);
        appenderDeny.addFilter(denyFilter);
        appenderDeny.addFilter(laterAcceptFilter);
        assertThat(appenderDeny.getFilterChainDecision("event"),
                is(FilterReply.DENY));
    }
}
