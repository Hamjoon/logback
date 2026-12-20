package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class FilterAttachableImplTest {

    /**
     * Simple concrete filter used for the tests. It always returns the
     * {@link FilterReply} supplied at construction time.
     */
    private static class SimpleFilter extends Filter<String> {
        private final FilterReply reply;

        SimpleFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            return reply;
        }
    }

    /**
     * Verify that a newly created {@link FilterAttachableImpl} returns
     * {@link FilterReply#NEUTRAL} when no filters are attached.
     */
    @Test
    public void getFilterChainDecision_empty_returnsNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        assertEquals(FilterReply.NEUTRAL, attachable.getFilterChainDecision("anyEvent"));
    }

    /**
     * Adding a single filter that returns {@link FilterReply#ACCEPT}
     * should cause the chain decision to be ACCEPT.
     */
    @Test
    public void addFilter_singleAccept_returnsAccept() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new SimpleFilter(FilterReply.ACCEPT));

        assertEquals(FilterReply.ACCEPT, attachable.getFilterChainDecision("msg"));
    }

    /**
     * When the first filter returns NEUTRAL and the second returns DENY,
     * the chain decision must be DENY.
     */
    @Test
    public void addFilters_neutralThenDeny_returnsDeny() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new SimpleFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new SimpleFilter(FilterReply.DENY));

        assertEquals(FilterReply.DENY, attachable.getFilterChainDecision("msg"));
    }

    /**
     * If all attached filters return NEUTRAL, the final decision must be NEUTRAL.
     */
    @Test
    public void addMultipleNeutralFilters_returnsNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new SimpleFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new SimpleFilter(FilterReply.NEUTRAL));

        assertEquals(FilterReply.NEUTRAL, attachable.getFilterChainDecision("msg"));
    }

    /**
     * After calling {@link FilterAttachableImpl#clearAllFilters()}, the filter
     * list must be empty and the decision should revert to NEUTRAL.
     */
    @Test
    public void clearAllFilters_emptiesListAndReturnsNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new SimpleFilter(FilterReply.ACCEPT));
        attachable.addFilter(new SimpleFilter(FilterReply.DENY));

        // Ensure filters are present before clearing
        assertFalse(attachable.getCopyOfAttachedFiltersList().isEmpty());

        attachable.clearAllFilters();

        // List must be empty
        assertTrue(attachable.getCopyOfAttachedFiltersList().isEmpty());

        // Decision must be NEUTRAL because there are no filters
        assertEquals(FilterReply.NEUTRAL, attachable.getFilterChainDecision("msg"));
    }

    /**
     * {@link FilterAttachableImpl#getCopyOfAttachedFiltersList()} must return a
     * new mutable list that is independent of the internal list.
     */
    @Test
    public void getCopyOfAttachedFiltersList_returnsCopyNotReference() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        SimpleFilter filter = new SimpleFilter(FilterReply.ACCEPT);
        attachable.addFilter(filter);

        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();

        // The copy should contain the same filter instance
        assertEquals(1, copy.size());
        assertSame(filter, copy.get(0));

        // Modifying the original (clearing) must not affect the copy
        attachable.clearAllFilters();
        assertEquals(1, copy.size());
        assertSame(filter, copy.get(0));
    }

    /**
     * Adding a {@code null} filter is allowed by the underlying list implementation.
     * When the chain is evaluated a {@link NullPointerException} is expected because
     * the implementation tries to invoke {@code decide} on a {@code null} element.
     */
    @Test(expected = NullPointerException.class)
    public void addFilter_null_thenDecisionThrowsNPE() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(null);
        // The following call should trigger NPE when the null filter is accessed
        attachable.getFilterChainDecision("msg");
    }

    /**
     * The decision method must tolerate a {@code null} event object as long as the
     * attached filter can handle it. This test uses a filter that simply returns
     * ACCEPT irrespective of the event value.
     */
    @Test
    public void getFilterChainDecision_nullEvent_returnsAccept() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new SimpleFilter(FilterReply.ACCEPT));

        assertEquals(FilterReply.ACCEPT, attachable.getFilterChainDecision(null));
    }

    /**
     * Verify that the internal filter list preserves insertion order.
     */
    @Test
    public void filterOrder_isPreserved() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        SimpleFilter first = new SimpleFilter(FilterReply.NEUTRAL);
        SimpleFilter second = new SimpleFilter(FilterReply.ACCEPT);
        attachable.addFilter(first);
        attachable.addFilter(second);

        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
        assertEquals(first, copy.get(0));
        assertEquals(second, copy.get(1));
    }
}
