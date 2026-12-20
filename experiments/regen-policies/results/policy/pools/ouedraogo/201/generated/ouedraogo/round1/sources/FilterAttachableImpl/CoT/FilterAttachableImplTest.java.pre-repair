package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.util.COWArrayList;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * JUnit 4 test suite for {@link FilterAttachableImpl}.
 *
 * The test class covers:
 * <ul>
 *   <li>All public methods of {@code FilterAttachableImpl}</li>
 *   <li>Typical usage scenarios</li>
 *   <li>Edge cases such as empty filter chain, null filters, and list copies</li>
 * </ul>
 */
public class FilterAttachableImplTest {

    /**
     * Simple concrete {@link Filter} implementation used throughout the tests.
     * It returns a predefined {@link FilterReply} regardless of the event.
     */
    private static class StubFilter<E> extends Filter<E> {
        private final FilterReply reply;

        StubFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(E event) {
            return reply;
        }
    }

    /**
     * ----------------------------------------------------------------------
     * Public method signatures extracted from FilterAttachableImpl<E>
     *
     * 1. void addFilter(Filter<E> newFilter)
     * 2. void clearAllFilters()
     * 3. FilterReply getFilterChainDecision(E event)
     * 4. List<Filter<E>> getCopyOfAttachedFiltersList()
     * ----------------------------------------------------------------------
     */

    /**
     * Basic test for {@code addFilter} and {@code getCopyOfAttachedFiltersList}.
     * Verifies that a filter added to the attachable appears in the returned copy.
     */
    @Test
    public void testAddFilterAndGetCopy() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        StubFilter<String> filter = new StubFilter<>(FilterReply.ACCEPT);
        attachable.addFilter(filter);

        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();

        assertEquals(1, copy.size());
        assertSame(filter, copy.get(0));
    }

    /**
     * Test that {@code clearAllFilters} removes all filters.
     */
    @Test
    public void testClearAllFilters() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new StubFilter<>(FilterReply.DENY));
        attachable.addFilter(new StubFilter<>(FilterReply.NEUTRAL));

        // Ensure filters are present before clearing
        assertFalse(attachable.getCopyOfAttachedFiltersList().isEmpty());

        attachable.clearAllFilters();

        assertTrue(attachable.getCopyOfAttachedFiltersList().isEmpty());
    }

    /**
     * Verify that {@code getFilterChainDecision} returns {@code NEUTRAL}
     * when no filters are attached.
     */
    @Test
    public void testDecisionWithNoFilters() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        FilterReply decision = attachable.getFilterChainDecision("any event");
        assertEquals(FilterReply.NEUTRAL, decision);
    }

    /**
     * Verify that the first filter returning {@code ACCEPT} short‑circuits
     * the chain and the result is {@code ACCEPT}.
     */
    @Test
    public void testDecisionFirstAcceptShortCircuits() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new StubFilter<>(FilterReply.ACCEPT));
        // This filter should never be consulted
        attachable.addFilter(new StubFilter<>(FilterReply.DENY));

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.ACCEPT, decision);
    }

    /**
     * Verify that the first filter returning {@code DENY} short‑circuits
     * the chain and the result is {@code DENY}.
     */
    @Test
    public void testDecisionFirstDenyShortCircuits() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new StubFilter<>(FilterReply.DENY));
        // This filter should never be consulted
        attachable.addFilter(new StubFilter<>(FilterReply.ACCEPT));

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.DENY, decision);
    }

    /**
     * Verify that a chain of {@code NEUTRAL} filters followed by an {@code ACCEPT}
     * yields {@code ACCEPT}.
     */
    @Test
    public void testDecisionNeutralThenAccept() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new StubFilter<>(FilterReply.NEUTRAL));
        attachable.addFilter(new StubFilter<>(FilterReply.NEUTRAL));
        attachable.addFilter(new StubFilter<>(FilterReply.ACCEPT));

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.ACCEPT, decision);
    }

    /**
     * Verify that a chain composed entirely of {@code NEUTRAL} filters
     * results in {@code NEUTRAL}.
     */
    @Test
    public void testDecisionAllNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new StubFilter<>(FilterReply.NEUTRAL));
        attachable.addFilter(new StubFilter<>(FilterReply.NEUTRAL));

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.NEUTRAL, decision);
    }

    /**
     * Edge case: Adding a {@code null} filter.
     * The underlying {@link COWArrayList} permits null entries; invoking
     * {@code getFilterChainDecision} should then throw a {@link NullPointerException}
     * when the null filter is dereferenced.
     */
    @Test(expected = NullPointerException.class)
    public void testAddNullFilterResultsInNPEOnDecision() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // Directly add null – this is allowed by COWArrayList.add()
        attachable.addFilter(null);

        // Trigger evaluation; a NPE is expected because the null filter cannot be invoked.
        attachable.getFilterChainDecision("event");
    }

    /**
     * Edge case: Ensure that the list returned by {@code getCopyOfAttachedFiltersList}
     * is a shallow copy – modifications to the returned list do not affect the internal
     * filter chain of the {@code FilterAttachableImpl} instance.
     */
    @Test
    public void testCopyIsIndependentFromInternalList() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        StubFilter<String> filter1 = new StubFilter<>(FilterReply.NEUTRAL);
        StubFilter<String> filter2 = new StubFilter<>(FilterReply.ACCEPT);

        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();

        // Modify the copy
        copy.clear();

        // Internal list should remain unchanged
        List<Filter<String>> afterModification = attachable.getCopyOfAttachedFiltersList();
        assertEquals(2, afterModification.size());
        assertSame(filter1, afterModification.get(0));
        assertSame(filter2, afterModification.get(1));
    }

    /**
     * Edge case: Passing a {@code null} event to {@code getFilterChainDecision}.
     * Filters in this test suite ignore the event value, so the method should
     * still return the appropriate {@link FilterReply} without throwing.
     */
    @Test
    public void testDecisionWithNullEvent() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new StubFilter<>(FilterReply.ACCEPT));

        // The event is null; the stub filter does not use it.
        FilterReply decision = attachable.getFilterChainDecision(null);
        assertEquals(FilterReply.ACCEPT, decision);
    }
}
