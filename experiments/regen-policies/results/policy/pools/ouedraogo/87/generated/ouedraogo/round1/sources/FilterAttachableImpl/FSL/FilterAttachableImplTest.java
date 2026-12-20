package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.util.COWArrayList;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class FilterAttachableImplTest {

    /**
     * Simple concrete filter used for the tests. It returns the
     * {@link FilterReply} supplied at construction time.
     */
    private static class SimpleFilter extends Filter<String> {
        private final FilterReply reply;

        SimpleFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            // The event value is irrelevant for these unit tests.
            return reply;
        }
    }

    @Test
    public void testAddAndRetrieveFilters() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        SimpleFilter f1 = new SimpleFilter(FilterReply.NEUTRAL);
        SimpleFilter f2 = new SimpleFilter(FilterReply.ACCEPT);
        SimpleFilter f3 = new SimpleFilter(FilterReply.DENY);

        attachable.addFilter(f1);
        attachable.addFilter(f2);
        attachable.addFilter(f3);

        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();

        assertEquals("Expected three filters after adding", 3, copy.size());
        assertSame("First filter should be f1", f1, copy.get(0));
        assertSame("Second filter should be f2", f2, copy.get(1));
        assertSame("Third filter should be f3", f3, copy.get(2));
    }

    @Test
    public void testClearAllFilters() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new SimpleFilter(FilterReply.ACCEPT));
        attachable.addFilter(new SimpleFilter(FilterReply.DENY));

        // Verify filters are present
        assertFalse("Filter list should not be empty before clear", attachable.getCopyOfAttachedFiltersList().isEmpty());

        // Clear and verify
        attachable.clearAllFilters();
        assertTrue("Filter list should be empty after clear", attachable.getCopyOfAttachedFiltersList().isEmpty());

        // When there are no filters, the decision must be NEUTRAL
        assertEquals("Decision with no filters must be NEUTRAL",
                FilterReply.NEUTRAL, attachable.getFilterChainDecision("any-event"));
    }

    @Test
    public void testGetFilterChainDecision_NoFilters() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        assertEquals("No filters should yield NEUTRAL",
                FilterReply.NEUTRAL, attachable.getFilterChainDecision("event"));
    }

    @Test
    public void testGetFilterChainDecision_AcceptFirst() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new SimpleFilter(FilterReply.ACCEPT));
        attachable.addFilter(new SimpleFilter(FilterReply.DENY)); // should never be consulted

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals("First ACCEPT filter must short‑circuit to ACCEPT",
                FilterReply.ACCEPT, decision);
    }

    @Test
    public void testGetFilterChainDecision_DenyFirst() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new SimpleFilter(FilterReply.DENY));
        attachable.addFilter(new SimpleFilter(FilterReply.ACCEPT)); // should never be consulted

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals("First DENY filter must short‑circuit to DENY",
                FilterReply.DENY, decision);
    }

    @Test
    public void testGetFilterChainDecision_NeutralThenAccept() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new SimpleFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new SimpleFilter(FilterReply.ACCEPT));
        attachable.addFilter(new SimpleFilter(FilterReply.DENY)); // should not be reached

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals("Neutral followed by ACCEPT must yield ACCEPT",
                FilterReply.ACCEPT, decision);
    }

    @Test
    public void testGetFilterChainDecision_AllNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new SimpleFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new SimpleFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new SimpleFilter(FilterReply.NEUTRAL));

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals("All NEUTRAL filters must result in NEUTRAL",
                FilterReply.NEUTRAL, decision);
    }

    @Test
    public void testCopyOfAttachedFiltersIsIndependent() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        SimpleFilter f1 = new SimpleFilter(FilterReply.NEUTRAL);
        SimpleFilter f2 = new SimpleFilter(FilterReply.ACCEPT);

        attachable.addFilter(f1);
        attachable.addFilter(f2);

        // Obtain a copy and mutate it
        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
        assertEquals("Copy should initially contain two filters", 2, copy.size());

        // Remove one element from the copy
        copy.remove(0);
        assertEquals("Copy should now contain one filter after removal", 1, copy.size());

        // Original internal list must stay unchanged
        List<Filter<String>> originalAgain = attachable.getCopyOfAttachedFiltersList();
        assertEquals("Original list must still contain two filters", 2, originalAgain.size());

        // Decision must still be based on the original chain (first NEUTRAL, then ACCEPT => ACCEPT)
        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals("Decision should still be based on original chain", FilterReply.ACCEPT, decision);
    }

    @Test
    public void testMultipleCallsReturnFreshCopies() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new SimpleFilter(FilterReply.NEUTRAL));

        List<Filter<String>> firstCopy = attachable.getCopyOfAttachedFiltersList();
        List<Filter<String>> secondCopy = attachable.getCopyOfAttachedFiltersList();

        assertNotSame("Each call must return a new List instance", firstCopy, secondCopy);
        assertEquals("Both copies should have identical content", firstCopy, secondCopy);
    }
}
