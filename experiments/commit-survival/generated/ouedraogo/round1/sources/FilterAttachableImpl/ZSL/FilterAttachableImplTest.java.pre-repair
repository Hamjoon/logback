package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.util.COWArrayList;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Unit tests for {@link FilterAttachableImpl}.
 *
 * The tests cover:
 * <ul>
 *   <li>adding filters and retrieving a copy of the attached list</li>
 *   <li>clearing the filter chain</li>
 *   <li>filter chain decision logic (NEUTRAL, ACCEPT, DENY)</li>
 *   <li>behaviour when no filters are attached</li>
 *   <li>immutability of the list returned by {@code getCopyOfAttachedFiltersList()}</li>
 * </ul>
 */
public class FilterAttachableImplTest {

    /**
     * Simple concrete {@link Filter} implementation that always returns the
     * {@link FilterReply} supplied at construction time.
     */
    private static class FixedReplyFilter extends Filter<String> {
        private final FilterReply reply;

        FixedReplyFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            // The event is not used – the filter is deterministic.
            return reply;
        }
    }

    @Test
    public void testAddFilterAndCopyListPreservesOrder() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        FixedReplyFilter f1 = new FixedReplyFilter(FilterReply.NEUTRAL);
        FixedReplyFilter f2 = new FixedReplyFilter(FilterReply.ACCEPT);
        FixedReplyFilter f3 = new FixedReplyFilter(FilterReply.DENY);

        attachable.addFilter(f1);
        attachable.addFilter(f2);
        attachable.addFilter(f3);

        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();

        // Verify size and order
        assertEquals(3, copy.size());
        assertSame(f1, copy.get(0));
        assertSame(f2, copy.get(1));
        assertSame(f3, copy.get(2));

        // Modifying the returned list must NOT affect the internal list
        copy.clear();
        assertEquals(3, attachable.getCopyOfAttachedFiltersList().size());
    }

    @Test
    public void testClearAllFiltersEmptiesChain() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new FixedReplyFilter(FilterReply.ACCEPT));
        attachable.addFilter(new FixedReplyFilter(FilterReply.DENY));

        // Ensure filters are present before clearing
        assertFalse(attachable.getCopyOfAttachedFiltersList().isEmpty());

        attachable.clearAllFilters();

        // After clearing, the list should be empty
        assertTrue(attachable.getCopyOfAttachedFiltersList().isEmpty());

        // Decision on any event must be NEUTRAL when no filters exist
        assertEquals(FilterReply.NEUTRAL, attachable.getFilterChainDecision("any-event"));
    }

    @Test
    public void testGetFilterChainDecisionAllNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new FixedReplyFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new FixedReplyFilter(FilterReply.NEUTRAL));

        // All filters return NEUTRAL, so the chain decision must be NEUTRAL
        assertEquals(FilterReply.NEUTRAL, attachable.getFilterChainDecision("event"));
    }

    @Test
    public void testGetFilterChainDecisionFirstAcceptStopsProcessing() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        FixedReplyFilter neutral = new FixedReplyFilter(FilterReply.NEUTRAL);
        FixedReplyFilter accept = new FixedReplyFilter(FilterReply.ACCEPT);
        FixedReplyFilter deny = new FixedReplyFilter(FilterReply.DENY); // should never be consulted

        attachable.addFilter(neutral);
        attachable.addFilter(accept);
        attachable.addFilter(deny);

        // The chain should stop at the ACCEPT filter and return ACCEPT
        assertEquals(FilterReply.ACCEPT, attachable.getFilterChainDecision("event"));
    }

    @Test
    public void testGetFilterChainDecisionFirstDenyStopsProcessing() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        FixedReplyFilter deny = new FixedReplyFilter(FilterReply.DENY);
        FixedReplyFilter accept = new FixedReplyFilter(FilterReply.ACCEPT); // should never be consulted

        attachable.addFilter(deny);
        attachable.addFilter(accept);

        // The chain should stop at the DENY filter and return DENY
        assertEquals(FilterReply.DENY, attachable.getFilterChainDecision("event"));
    }

    @Test
    public void testGetFilterChainDecisionMixedNeutralThenDeny() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new FixedReplyFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new FixedReplyFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new FixedReplyFilter(FilterReply.DENY));
        attachable.addFilter(new FixedReplyFilter(FilterReply.ACCEPT)); // should not be reached

        assertEquals(FilterReply.DENY, attachable.getFilterChainDecision("event"));
    }

    @Test
    public void testGetCopyOfAttachedFiltersListIsIndependentInstance() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        FixedReplyFilter filter = new FixedReplyFilter(FilterReply.NEUTRAL);
        attachable.addFilter(filter);

        List<Filter<String>> firstCopy = attachable.getCopyOfAttachedFiltersList();
        List<Filter<String>> secondCopy = attachable.getCopyOfAttachedFiltersList();

        // The two copies should be distinct objects (modifying one does not affect the other)
        assertNotSame(firstCopy, secondCopy);
        assertEquals(1, firstCopy.size());
        assertEquals(1, secondCopy.size());

        // Removing an element from one copy must not affect the other or the internal list
        firstCopy.remove(0);
        assertEquals(0, firstCopy.size());
        assertEquals(1, secondCopy.size());
        assertEquals(1, attachable.getCopyOfAttachedFiltersList().size());
    }

    @Test
    public void testAddFilterMultipleTimesAndDecisionOrderPreserved() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // Add filters in a specific order: NEUTRAL, DENY, ACCEPT
        attachable.addFilter(new FixedReplyFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new FixedReplyFilter(FilterReply.DENY));
        attachable.addFilter(new FixedReplyFilter(FilterReply.ACCEPT));

        // Decision should be DENY (first non‑neutral)
        assertEquals(FilterReply.DENY, attachable.getFilterChainDecision("event"));
    }
}
