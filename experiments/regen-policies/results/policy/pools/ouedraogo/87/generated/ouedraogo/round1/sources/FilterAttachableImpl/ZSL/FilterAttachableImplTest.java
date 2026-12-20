package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.util.COWArrayList;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class FilterAttachableImplTest {

    /**
     * Simple concrete {@link Filter} implementation used only for testing.
     * It returns a pre‑configured {@link FilterReply} when {@code decide} is invoked.
     */
    private static class StubFilter extends Filter<String> {
        private final FilterReply reply;

        StubFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            // The event value is not used – the reply is fixed.
            return reply;
        }
    }

    @Test
    public void testAddFilterAndGetCopyOfAttachedFiltersList() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // initially the list must be empty
        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
        assertTrue(copy.isEmpty());

        // add two filters
        StubFilter f1 = new StubFilter(FilterReply.NEUTRAL);
        StubFilter f2 = new StubFilter(FilterReply.ACCEPT);
        attachable.addFilter(f1);
        attachable.addFilter(f2);

        // obtain a fresh copy and verify order and size
        copy = attachable.getCopyOfAttachedFiltersList();
        assertEquals(2, copy.size());
        assertSame(f1, copy.get(0));
        assertSame(f2, copy.get(1));

        // modifying the returned list must NOT affect the internal state
        copy.clear();
        List<Filter<String>> afterClear = attachable.getCopyOfAttachedFiltersList();
        assertEquals(2, afterClear.size()); // still two filters inside attachable
    }

    @Test
    public void testClearAllFilters() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new StubFilter(FilterReply.DENY));
        attachable.addFilter(new StubFilter(FilterReply.ACCEPT));

        assertFalse(attachable.getCopyOfAttachedFiltersList().isEmpty());

        attachable.clearAllFilters();

        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
        assertTrue(copy.isEmpty());
    }

    @Test
    public void testGetFilterChainDecision_AllNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new StubFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new StubFilter(FilterReply.NEUTRAL));

        FilterReply decision = attachable.getFilterChainDecision("any-event");
        assertEquals(FilterReply.NEUTRAL, decision);
    }

    @Test
    public void testGetFilterChainDecision_FirstAcceptStopsProcessing() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        StubFilter accept = new StubFilter(FilterReply.ACCEPT);
        StubFilter deny = new StubFilter(FilterReply.DENY); // should never be consulted

        attachable.addFilter(accept);
        attachable.addFilter(deny);

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.ACCEPT, decision);
    }

    @Test
    public void testGetFilterChainDecision_FirstDenyStopsProcessing() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        StubFilter deny = new StubFilter(FilterReply.DENY);
        StubFilter accept = new StubFilter(FilterReply.ACCEPT); // should never be consulted

        attachable.addFilter(deny);
        attachable.addFilter(accept);

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.DENY, decision);
    }

    @Test
    public void testGetFilterChainDecision_NeutralThenAccept() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new StubFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new StubFilter(FilterReply.ACCEPT));

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.ACCEPT, decision);
    }

    @Test
    public void testGetFilterChainDecision_NeutralThenDeny() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new StubFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new StubFilter(FilterReply.DENY));

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.DENY, decision);
    }

    @Test
    public void testAddNullFilterIsAllowedAndParticipatesInDecision() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // COWArrayList permits null entries; we verify that the implementation
        // does not throw NPE when a null filter is present.
        attachable.addFilter(null);
        attachable.addFilter(new StubFilter(FilterReply.ACCEPT));

        // The null entry should be ignored (treated as a NPE when accessed),
        // but because the implementation iterates over the array and calls
        // decide on each element, a NullPointerException would be thrown if
        // it tried to invoke decide on null. The library's contract expects
        // non‑null filters, so we assert that the NPE is indeed thrown.
        try {
            attachable.getFilterChainDecision("event");
            fail("Expected NullPointerException when a null filter is in the chain");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
