package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FilterAttachableImpl}.
 *
 * The tests cover:
 * 1. Normal usage of all public methods.
 * 2. Edge‑case scenarios such as empty filter chain, null filters,
 *    and verification that the returned copy of the filter list is detached.
 * 3. Decision logic of {@code getFilterChainDecision} for the three possible
 *    {@link FilterReply} outcomes and for a chain consisting solely of
 *    {@link FilterReply#NEUTRAL}.
 *
 * No external mocking frameworks are used – a tiny concrete {@link Filter}
 * implementation is defined locally for the purpose of the tests.
 */
public class FilterAttachableImplTest {

    /**
     * Simple concrete filter that returns a predefined {@link FilterReply}
     * and records whether {@code decide} was invoked.
     */
    private static class StubFilter extends Filter<String> {
        private final FilterReply reply;
        private boolean decideCalled = false;
        private String receivedEvent = null;

        StubFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            decideCalled = true;
            receivedEvent = event;
            return reply;
        }

        boolean wasDecideCalled() {
            return decideCalled;
        }

        String getReceivedEvent() {
            return receivedEvent;
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Tests for addFilter, clearAllFilters and getCopyOfAttachedFiltersList */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddFilterAndCopyListIsDetached() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        StubFilter f1 = new StubFilter(FilterReply.NEUTRAL);
        StubFilter f2 = new StubFilter(FilterReply.ACCEPT);

        attachable.addFilter(f1);
        attachable.addFilter(f2);

        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();

        // The copy should contain the two filters in insertion order
        assertEquals(2, copy.size());
        assertSame(f1, copy.get(0));
        assertSame(f2, copy.get(1));

        // Modifying the copy must NOT affect the internal list
        copy.clear();
        List<Filter<String>> copyAfterClear = attachable.getCopyOfAttachedFiltersList();
        assertEquals(2, copyAfterClear.size());
    }

    @Test
    public void testClearAllFiltersEmptiesChain() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new StubFilter(FilterReply.ACCEPT));
        attachable.addFilter(new StubFilter(FilterReply.DENY));

        // Ensure filters are present
        assertFalse(attachable.getCopyOfAttachedFiltersList().isEmpty());

        // Clear and verify
        attachable.clearAllFilters();
        assertTrue(attachable.getCopyOfAttachedFiltersList().isEmpty());

        // Decision on an empty chain must be NEUTRAL
        assertEquals(FilterReply.NEUTRAL, attachable.getFilterChainDecision("any"));
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullFilterLeadsToNPEOnDecision() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // Adding a null filter is allowed by the underlying list,
        // but later decision processing will throw NPE.
        attachable.addFilter(null);
        // The following call should trigger a NullPointerException
        // when the implementation tries to invoke decide() on the null entry.
        attachable.getFilterChainDecision("event");
    }

    /* --------------------------------------------------------------------- */
    /* 2. Tests for getFilterChainDecision – normal decision flow            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDecisionAcceptFirstFilter() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        StubFilter accept = new StubFilter(FilterReply.ACCEPT);
        StubFilter later = new StubFilter(FilterReply.DENY); // should never be consulted

        attachable.addFilter(accept);
        attachable.addFilter(later);

        FilterReply result = attachable.getFilterChainDecision("msg");
        assertEquals(FilterReply.ACCEPT, result);
        assertTrue(accept.wasDecideCalled());
        assertFalse(later.wasDecideCalled()); // short‑circuit
    }

    @Test
    public void testDecisionDenyFirstFilter() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        StubFilter deny = new StubFilter(FilterReply.DENY);
        StubFilter later = new StubFilter(FilterReply.ACCEPT);

        attachable.addFilter(deny);
        attachable.addFilter(later);

        FilterReply result = attachable.getFilterChainDecision("msg");
        assertEquals(FilterReply.DENY, result);
        assertTrue(deny.wasDecideCalled());
        assertFalse(later.wasDecideCalled());
    }

    @Test
    public void testDecisionNeutralThenAccept() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        StubFilter neutral = new StubFilter(FilterReply.NEUTRAL);
        StubFilter accept = new StubFilter(FilterReply.ACCEPT);

        attachable.addFilter(neutral);
        attachable.addFilter(accept);

        FilterReply result = attachable.getFilterChainDecision("msg");
        assertEquals(FilterReply.ACCEPT, result);
        assertTrue(neutral.wasDecideCalled());
        assertTrue(accept.wasDecideCalled());
    }

    @Test
    public void testDecisionAllNeutralReturnsNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new StubFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new StubFilter(FilterReply.NEUTRAL));

        FilterReply result = attachable.getFilterChainDecision("msg");
        assertEquals(FilterReply.NEUTRAL, result);
    }

    @Test
    public void testDecisionEmptyChainReturnsNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        // No filters added
        FilterReply result = attachable.getFilterChainDecision("msg");
        assertEquals(FilterReply.NEUTRAL, result);
    }

    @Test
    public void testDecisionWithNullEventPropagatesToFilters() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        StubFilter filter = new StubFilter(FilterReply.NEUTRAL);
        attachable.addFilter(filter);

        // The filter receives a null event; we just ensure no exception is thrown
        FilterReply result = attachable.getFilterChainDecision(null);
        assertEquals(FilterReply.NEUTRAL, result);
        assertTrue(filter.wasDecideCalled());
        assertNull(filter.getReceivedEvent());
    }
}
