package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.util.COWArrayList;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class FilterAttachableImplTest {

    /**
     * Simple concrete Filter used for testing. It returns a pre‑configured
     * {@link FilterReply} regardless of the event received.
     */
    private static class StubFilter extends Filter<String> {
        private final FilterReply reply;

        StubFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            return reply;
        }
    }

    /**
     * 1. List all public methods of {@link FilterAttachableImpl}
     *
     * - void addFilter(Filter<E> newFilter)
     * - void clearAllFilters()
     * - List<Filter<E>> getCopyOfAttachedFiltersList()
     * - FilterReply getFilterChainDecision(E event)
     *
     * The tests below cover each of these methods.
     */

    @Test
    public void testAddFilterAndCopyList() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        StubFilter filter = new StubFilter(FilterReply.ACCEPT);
        attachable.addFilter(filter);

        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
        assertEquals(1, copy.size());
        assertSame(filter, copy.get(0));
    }

    @Test
    public void testClearAllFilters() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new StubFilter(FilterReply.ACCEPT));
        attachable.addFilter(new StubFilter(FilterReply.DENY));

        attachable.clearAllFilters();

        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
        assertTrue(copy.isEmpty());

        // With no filters the decision must be NEUTRAL
        assertEquals(FilterReply.NEUTRAL, attachable.getFilterChainDecision("any"));
    }

    @Test
    public void testGetFilterChainDecision_NoFilters() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        assertEquals(FilterReply.NEUTRAL, attachable.getFilterChainDecision("event"));
    }

    @Test
    public void testGetFilterChainDecision_FirstAcceptStopsProcessing() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new StubFilter(FilterReply.ACCEPT));
        attachable.addFilter(new StubFilter(FilterReply.DENY)); // should never be consulted

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.ACCEPT, decision);
    }

    @Test
    public void testGetFilterChainDecision_FirstDenyStopsProcessing() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new StubFilter(FilterReply.DENY));
        attachable.addFilter(new StubFilter(FilterReply.ACCEPT)); // should never be consulted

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
    public void testGetFilterChainDecision_AllNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new StubFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new StubFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new StubFilter(FilterReply.NEUTRAL));

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.NEUTRAL, decision);
    }

    @Test
    public void testCopyListIsIndependentFromInternalState() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        StubFilter filter1 = new StubFilter(FilterReply.ACCEPT);
        attachable.addFilter(filter1);

        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
        // modify the copy
        copy.add(new StubFilter(FilterReply.DENY));

        // internal list must remain unchanged
        List<Filter<String>> internalCopy = attachable.getCopyOfAttachedFiltersList();
        assertEquals(1, internalCopy.size());
        assertSame(filter1, internalCopy.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullFilterLeadsToNPEOnDecision() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(null); // allowed by the implementation
        // The next call will try to invoke decide on a null element -> NPE
        attachable.getFilterChainDecision("event");
    }
}
