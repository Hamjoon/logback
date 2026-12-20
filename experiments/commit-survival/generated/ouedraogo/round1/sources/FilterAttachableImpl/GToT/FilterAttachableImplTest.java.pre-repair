package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class FilterAttachableImplTest {

    /**
     * Simple concrete filter used for the tests. It returns the {@link FilterReply}
     * supplied at construction time.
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
     * Filter that throws a RuntimeException when {@code decide} is called.
     */
    private static class ThrowingFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            throw new RuntimeException("forced exception");
        }
    }

    /**
     * Extracted public methods of {@link FilterAttachableImpl}:
     *
     * <ul>
     *   <li>void addFilter(Filter&lt;E&gt; newFilter)</li>
     *   <li>void clearAllFilters()</li>
     *   <li>FilterReply getFilterChainDecision(E event)</li>
     *   <li>List&lt;Filter&lt;E&gt;&gt; getCopyOfAttachedFiltersList()</li>
     * </ul>
     */

    @Test
    public void testAddFilterAndDecision_Accept() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new SimpleFilter(FilterReply.ACCEPT));

        FilterReply decision = attachable.getFilterChainDecision("any event");
        assertEquals(FilterReply.ACCEPT, decision);
    }

    @Test
    public void testAddMultipleFilters_DecisionOrder() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        // First filter denies, second accepts – the first decision must win.
        attachable.addFilter(new SimpleFilter(FilterReply.DENY));
        attachable.addFilter(new SimpleFilter(FilterReply.ACCEPT));

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.DENY, decision);
    }

    @Test
    public void testAllNeutralFilters_ReturnNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new SimpleFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new SimpleFilter(FilterReply.NEUTRAL));

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.NEUTRAL, decision);
    }

    @Test
    public void testNoFilters_ReturnNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        // No filters added.
        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.NEUTRAL, decision);
    }

    @Test
    public void testClearAllFilters() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new SimpleFilter(FilterReply.ACCEPT));
        attachable.clearAllFilters();

        // After clearing, decision must be NEUTRAL.
        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.NEUTRAL, decision);

        // The copy of the attached filters list must be empty.
        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
        assertTrue(copy.isEmpty());
    }

    @Test
    public void testGetCopyOfAttachedFiltersList_IsIndependent() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        SimpleFilter filter = new SimpleFilter(FilterReply.ACCEPT);
        attachable.addFilter(filter);

        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
        assertEquals(1, copy.size());
        assertSame(filter, copy.get(0));

        // Mutate the copy and verify the original list inside attachable is unchanged.
        copy.clear();
        assertTrue(copy.isEmpty());

        // The internal list should still contain the filter.
        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.ACCEPT, decision);
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullFilter_ThenDecisionThrowsNPE() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(null); // allowed by COWArrayList, but will cause NPE later
        // The following call should trigger a NullPointerException because the
        // internal array contains a null entry.
        attachable.getFilterChainDecision("event");
    }

    @Test(expected = RuntimeException.class)
    public void testFilterThrowsException_Propagates() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new ThrowingFilter());

        // The exception thrown by the filter should propagate out of
        // getFilterChainDecision.
        attachable.getFilterChainDecision("event");
    }
}
