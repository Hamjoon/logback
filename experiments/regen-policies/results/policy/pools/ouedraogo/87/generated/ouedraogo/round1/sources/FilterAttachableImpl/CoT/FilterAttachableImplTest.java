package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.util.COWArrayList;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * JUnit 4 tests for {@link FilterAttachableImpl}.
 */
public class FilterAttachableImplTest {

    /**
     * Simple event class used for the generic type parameter.
     */
    private static class TestEvent {
        final String message;
        TestEvent(String message) { this.message = message; }
    }

    /**
     * A filter that always returns {@link FilterReply#ACCEPT}.
     */
    private static class AcceptFilter extends Filter<TestEvent> {
        @Override
        public FilterReply decide(TestEvent event) {
            return FilterReply.ACCEPT;
        }
    }

    /**
     * A filter that always returns {@link FilterReply#DENY}.
     */
    private static class DenyFilter extends Filter<TestEvent> {
        @Override
        public FilterReply decide(TestEvent event) {
            return FilterReply.DENY;
        }
    }

    /**
     * A filter that always returns {@link FilterReply#NEUTRAL}.
     */
    private static class NeutralFilter extends Filter<TestEvent> {
        @Override
        public FilterReply decide(TestEvent event) {
            return FilterReply.NEUTRAL;
        }
    }

    // -------------------------------------------------------------------------
    // Public methods of FilterAttachableImpl (extracted)
    // -------------------------------------------------------------------------
    // void addFilter(Filter<E> newFilter)
    // void clearAllFilters()
    // List<Filter<E>> getCopyOfAttachedFiltersList()
    // FilterReply getFilterChainDecision(E event)

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testAddFilterAndCopyList() {
        FilterAttachableImpl<TestEvent> attachable = new FilterAttachableImpl<>();
        AcceptFilter accept = new AcceptFilter();
        DenyFilter deny = new DenyFilter();

        attachable.addFilter(accept);
        attachable.addFilter(deny);

        List<Filter<TestEvent>> copy = attachable.getCopyOfAttachedFiltersList();
        assertEquals(2, copy.size());
        assertSame(accept, copy.get(0));
        assertSame(deny, copy.get(1));
    }

    @Test
    public void testClearAllFilters() {
        FilterAttachableImpl<TestEvent> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new AcceptFilter());
        attachable.addFilter(new DenyFilter());

        attachable.clearAllFilters();

        assertTrue(attachable.getCopyOfAttachedFiltersList().isEmpty());
        // With no filters the decision must be NEUTRAL
        FilterReply reply = attachable.getFilterChainDecision(new TestEvent("msg"));
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testGetCopyIsIndependent() {
        FilterAttachableImpl<TestEvent> attachable = new FilterAttachableImpl<>();
        AcceptFilter accept = new AcceptFilter();
        attachable.addFilter(accept);

        List<Filter<TestEvent>> copy = attachable.getCopyOfAttachedFiltersList();
        assertEquals(1, copy.size());

        // modify the copy
        copy.clear();

        // original list must stay unchanged
        List<Filter<TestEvent>> original = attachable.getCopyOfAttachedFiltersList();
        assertEquals(1, original.size());
        assertSame(accept, original.get(0));
    }

    @Test
    public void testGetFilterChainDecision_NoFilters() {
        FilterAttachableImpl<TestEvent> attachable = new FilterAttachableImpl<>();
        FilterReply reply = attachable.getFilterChainDecision(new TestEvent("none"));
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testGetFilterChainDecision_AllNeutral() {
        FilterAttachableImpl<TestEvent> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new NeutralFilter());
        attachable.addFilter(new NeutralFilter());

        FilterReply reply = attachable.getFilterChainDecision(new TestEvent("neutral"));
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testGetFilterChainDecision_AcceptFirst() {
        FilterAttachableImpl<TestEvent> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new AcceptFilter());
        attachable.addFilter(new DenyFilter()); // should never be consulted

        FilterReply reply = attachable.getFilterChainDecision(new TestEvent("accept"));
        assertEquals(FilterReply.ACCEPT, reply);
    }

    @Test
    public void testGetFilterChainDecision_DenyFirst() {
        FilterAttachableImpl<TestEvent> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new DenyFilter());
        attachable.addFilter(new AcceptFilter()); // should never be consulted

        FilterReply reply = attachable.getFilterChainDecision(new TestEvent("deny"));
        assertEquals(FilterReply.DENY, reply);
    }

    @Test
    public void testGetFilterChainDecision_NeutralThenAccept() {
        FilterAttachableImpl<TestEvent> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new NeutralFilter());
        attachable.addFilter(new AcceptFilter());

        FilterReply reply = attachable.getFilterChainDecision(new TestEvent("neutral-then-accept"));
        assertEquals(FilterReply.ACCEPT, reply);
    }

    @Test
    public void testGetFilterChainDecision_NeutralThenDeny() {
        FilterAttachableImpl<TestEvent> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new NeutralFilter());
        attachable.addFilter(new DenyFilter());

        FilterReply reply = attachable.getFilterChainDecision(new TestEvent("neutral-then-deny"));
        assertEquals(FilterReply.DENY, reply);
    }

    // -------------------------------------------------------------------------
    // Edge‑case / exception tests
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testAddFilter_NullAndDecisionThrowsNPE() {
        FilterAttachableImpl<TestEvent> attachable = new FilterAttachableImpl<>();
        // Adding a null filter is allowed by the underlying COWArrayList,
        // but a NullPointerException will be thrown when the chain is evaluated.
        attachable.addFilter(null);
        attachable.getFilterChainDecision(new TestEvent("null"));
    }

    @Test
    public void testGetCopyOfAttachedFiltersList_ModifyingReturnedListDoesNotAffectInternalState() {
        FilterAttachableImpl<TestEvent> attachable = new FilterAttachableImpl<>();
        AcceptFilter accept = new AcceptFilter();
        attachable.addFilter(accept);

        List<Filter<TestEvent>> copy = attachable.getCopyOfAttachedFiltersList();
        // modify the copy (add a new filter)
        copy.add(new DenyFilter());

        // internal list must still contain only the original filter
        List<Filter<TestEvent>> afterModification = attachable.getCopyOfAttachedFiltersList();
        assertEquals(1, afterModification.size());
        assertSame(accept, afterModification.get(0));
    }
}
