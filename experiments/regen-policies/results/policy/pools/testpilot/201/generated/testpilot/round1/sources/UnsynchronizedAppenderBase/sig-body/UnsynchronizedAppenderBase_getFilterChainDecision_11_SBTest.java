package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests the {@link UnsynchronizedAppenderBase#getFilterChainDecision(Object)} method.
 * The method simply delegates to the internal {@link FilterAttachableImpl} and therefore
 * the test verifies that the delegation works correctly with different filter configurations.
 */
public class UnsynchronizedAppenderBase_getFilterChainDecision_11_SBTest {

    /**
     * Simple {@link Filter} implementation that always returns a predefined {@link FilterReply}.
     */
    private static class ConstantReplyFilter extends Filter<String> {
        private final FilterReply reply;

        ConstantReplyFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            return reply;
        }
    }

    @Test
    public void testGetFilterChainDecision() {
        // --------------------------------------------------------------------
        // Scenario 1: first non‑NEUTRAL reply should be returned.
        // --------------------------------------------------------------------
        UnsynchronizedAppenderBase<String> appender1 = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for test
            }
        };
        // Filters: NEUTRAL -> DENY -> ACCEPT
        appender1.addFilter(new ConstantReplyFilter(FilterReply.NEUTRAL));
        appender1.addFilter(new ConstantReplyFilter(FilterReply.DENY));
        appender1.addFilter(new ConstantReplyFilter(FilterReply.ACCEPT));

        FilterReply decision1 = appender1.getFilterChainDecision("event1");
        assertThat("The first non‑NEUTRAL reply (DENY) should be returned", decision1, is(FilterReply.DENY));

        // --------------------------------------------------------------------
        // Scenario 2: all filters return NEUTRAL → result should be NEUTRAL.
        // --------------------------------------------------------------------
        UnsynchronizedAppenderBase<String> appender2 = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for test
            }
        };
        appender2.addFilter(new ConstantReplyFilter(FilterReply.NEUTRAL));
        appender2.addFilter(new ConstantReplyFilter(FilterReply.NEUTRAL));

        FilterReply decision2 = appender2.getFilterChainDecision("event2");
        assertThat("When all filters are NEUTRAL the decision must be NEUTRAL", decision2, is(FilterReply.NEUTRAL));
    }
}
