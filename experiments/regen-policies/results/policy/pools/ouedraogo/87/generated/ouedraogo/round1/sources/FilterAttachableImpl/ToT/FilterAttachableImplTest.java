package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FilterAttachableImpl}.
 *
 * <p>All tests use only the public API that is visible in the source
 * snippet provided in the exercise.  No external mocking frameworks are
 * used for {@link Filter}, {@link FilterReply} or {@link COWArrayList}
 * (the latter is exercised indirectly through {@link FilterAttachableImpl}).
 */
public class FilterAttachableImplTest {

    /**
     * Simple concrete {@link Filter} implementation that always returns a
     * predefined {@link FilterReply}.  This allows us to control the
     * behaviour of the filter chain without resorting to mocking.
     */
    private static final class StubFilter extends Filter<String> {
        private final FilterReply reply;

        StubFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            // The event value is irrelevant for the stub – we only need a
            // deterministic reply.
            return reply;
        }
    }

    /* --------------------------------------------------------------------- */
    /*  1.  getFilterChainDecision – empty chain returns NEUTRAL               */
    /* --------------------------------------------------------------------- */
    @Test
    public void emptyFilterChainReturnsNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        FilterReply decision = attachable.getFilterChainDecision("any-event");
        assertEquals("When no filters are attached the decision must be NEUTRAL",
                FilterReply.NEUTRAL, decision);
    }

    /* --------------------------------------------------------------------- */
    /*  2.  getFilterChainDecision – first ACCEPT or DENY wins                */
    /* --------------------------------------------------------------------- */
    @Test
    public void firstDecisiveFilterStopsIteration() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // Order matters: the first filter that returns ACCEPT/DENY should be
        // the final result, later filters must be ignored.
        StubFilter denyFilter   = new StubFilter(FilterReply.DENY);
        StubFilter acceptFilter = new StubFilter(FilterReply.ACCEPT);
        StubFilter neutralFilter = new StubFilter(FilterReply.NEUTRAL);

        // DENY should win
        attachable.addFilter(denyFilter);
        attachable.addFilter(acceptFilter);
        attachable.addFilter(neutralFilter);
        assertEquals("DENY should be returned immediately",
                FilterReply.DENY,
                attachable.getFilterChainDecision("event"));

        // Reset and test ACCEPT wins
        attachable.clearAllFilters();
        attachable.addFilter(neutralFilter);
        attachable.addFilter(acceptFilter);
        attachable.addFilter(denyFilter); // should never be consulted
        assertEquals("ACCEPT should be returned as soon as it appears",
                FilterReply.ACCEPT,
                attachable.getFilterChainDecision("event"));
    }

    /* --------------------------------------------------------------------- */
    /*  3.  addFilter + getCopyOfAttachedFiltersList – list reflects adds      */
    /* --------------------------------------------------------------------- */
    @Test
    public void addFilterAndCopyListReflectsState() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        StubFilter f1 = new StubFilter(FilterReply.NEUTRAL);
        StubFilter f2 = new StubFilter(FilterReply.ACCEPT);

        attachable.addFilter(f1);
        attachable.addFilter(f2);

        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();

        // The copy must contain the same filters in the same order.
        assertEquals("Copy should contain exactly two filters", 2, copy.size());
        assertSame("First element must be the first filter added", f1, copy.get(0));
        assertSame("Second element must be the second filter added", f2, copy.get(1));

        // Modifying the returned list must not affect the internal state.
        copy.clear();
        assertEquals("Internal list must stay unchanged after external clear()",
                2, attachable.getCopyOfAttachedFiltersList().size());
    }

    /* --------------------------------------------------------------------- */
    /*  4.  clearAllFilters – removes every filter and restores neutrality    */
    /* --------------------------------------------------------------------- */
    @Test
    public void clearAllFiltersEmptiesChain() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new StubFilter(FilterReply.DENY));
        attachable.addFilter(new StubFilter(FilterReply.ACCEPT));

        // Ensure there is at least one filter before clearing.
        assertFalse("Filter list should not be empty before clear()",
                attachable.getCopyOfAttachedFiltersList().isEmpty());

        attachable.clearAllFilters();

        // After clearing, the chain must be empty and decision must be NEUTRAL.
        assertTrue("Filter list must be empty after clearAllFilters()",
                attachable.getCopyOfAttachedFiltersList().isEmpty());

        assertEquals("Decision on an empty chain must be NEUTRAL after clear",
                FilterReply.NEUTRAL,
                attachable.getFilterChainDecision("any-event"));
    }

    /* --------------------------------------------------------------------- */
    /*  5.  Defensive copy – the list returned is a new mutable instance       */
    /* --------------------------------------------------------------------- */
    @Test
    public void getCopyOfAttachedFiltersListReturnsMutableCopy() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        StubFilter filter = new StubFilter(FilterReply.NEUTRAL);
        attachable.addFilter(filter);

        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();

        // The returned list must be mutable (ArrayList) – we can add/remove.
        copy.remove(filter);
        assertEquals("Removing from the copy must not affect the original list",
                1, attachable.getCopyOfAttachedFiltersList().size());

        copy.add(new StubFilter(FilterReply.DENY));
        assertEquals("Adding to the copy must not affect the original list",
                1, attachable.getCopyOfAttachedFiltersList().size());
    }
}
