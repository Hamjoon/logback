package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link FilterAttachableImpl}.
 * <p>
 * The tests verify the contract of adding, clearing and copying filters as well as
 * the decision logic performed by {@link FilterAttachableImpl#getFilterChainDecision(Object)}.
 * </p>
 */
public class FilterAttachableImplTest {

    /**
     * Simple concrete {@link Filter} implementation used for testing.
     * It returns a pre‑configured {@link FilterReply} for every {@code decide} call.
     */
    private static class StubFilter extends Filter<Object> {
        private final FilterReply reply;

        StubFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(Object event) {
            // The event is irrelevant for this stub; we simply return the configured reply.
            return reply;
        }
    }

    @Test
    public void testAddFilterAndCopyList() {
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // initially the list must be empty
        List<Filter<Object>> copy = attachable.getCopyOfAttachedFiltersList();
        assertTrue(copy.isEmpty());

        // add a filter and verify the copy reflects the addition
        StubFilter filter = new StubFilter(FilterReply.NEUTRAL);
        attachable.addFilter(filter);

        copy = attachable.getCopyOfAttachedFiltersList();
        assertEquals(1, copy.size());
        assertSame(filter, copy.get(0));

        // add a second filter and verify order is preserved
        StubFilter second = new StubFilter(FilterReply.ACCEPT);
        attachable.addFilter(second);

        copy = attachable.getCopyOfAttachedFiltersList();
        assertEquals(2, copy.size());
        assertSame(filter, copy.get(0));
        assertSame(second, copy.get(1));
    }

    @Test
    public void testClearAllFilters() {
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new StubFilter(FilterReply.DENY));
        attachable.addFilter(new StubFilter(FilterReply.ACCEPT));

        // ensure filters are present before clearing
        assertFalse(attachable.getCopyOfAttachedFiltersList().isEmpty());

        // clear and verify the internal list is empty
        attachable.clearAllFilters();
        List<Filter<Object>> copy = attachable.getCopyOfAttachedFiltersList();
        assertTrue(copy.isEmpty());
    }

    @Test
    public void testGetFilterChainDecisionWhenNoFilters() {
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // No filters attached – the decision must be NEUTRAL
        FilterReply decision = attachable.getFilterChainDecision(new Object());
        assertEquals(FilterReply.NEUTRAL, decision);
    }

    @Test
    public void testGetFilterChainDecisionAllNeutral() {
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new StubFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new StubFilter(FilterReply.NEUTRAL));

        FilterReply decision = attachable.getFilterChainDecision(new Object());
        // All filters are neutral, so the overall decision is NEUTRAL
        assertEquals(FilterReply.NEUTRAL, decision);
    }

    @Test
    public void testGetFilterChainDecisionStopsAtAccept() {
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // First filter returns NEUTRAL, second returns ACCEPT, third returns DENY (should not be consulted)
        attachable.addFilter(new StubFilter(FilterReply.NEUTRAL));
        StubFilter acceptFilter = new StubFilter(FilterReply.ACCEPT);
        attachable.addFilter(acceptFilter);
        StubFilter denyFilter = new StubFilter(FilterReply.DENY);
        attachable.addFilter(denyFilter);

        FilterReply decision = attachable.getFilterChainDecision(new Object());

        // The chain must stop at the ACCEPT filter – DENY must never be reached
        assertEquals(FilterReply.ACCEPT, decision);
    }

    @Test
    public void testGetFilterChainDecisionStopsAtDeny() {
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // First filter returns DENY, subsequent filters should be ignored
        StubFilter denyFilter = new StubFilter(FilterReply.DENY);
        attachable.addFilter(denyFilter);
        attachable.addFilter(new StubFilter(FilterReply.ACCEPT));
        attachable.addFilter(new StubFilter(FilterReply.NEUTRAL));

        FilterReply decision = attachable.getFilterChainDecision(new Object());

        // The first DENY decides the outcome
        assertEquals(FilterReply.DENY, decision);
    }

    @Test
    public void testGetCopyOfAttachedFiltersListIsIndependent() {
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        StubFilter filter = new StubFilter(FilterReply.NEUTRAL);
        attachable.addFilter(filter);

        List<Filter<Object>> copy1 = attachable.getCopyOfAttachedFiltersList();
        List<Filter<Object>> copy2 = attachable.getCopyOfAttachedFiltersList();

        // The two copies must be distinct objects
        assertNotSame(copy1, copy2);
        // Modifying one copy must not affect the other nor the internal state
        copy1.clear();
        assertEquals(1, copy2.size());
        assertEquals(1, attachable.getCopyOfAttachedFiltersList().size());
    }

    @Test
    public void testAddMultipleFiltersAndDecisionOrder() {
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Order: NEUTRAL -> DENY -> ACCEPT
        attachable.addFilter(new StubFilter(FilterReply.NEUTRAL));
        StubFilter denyFilter = new StubFilter(FilterReply.DENY);
        attachable.addFilter(denyFilter);
        StubFilter acceptFilter = new StubFilter(FilterReply.ACCEPT);
        attachable.addFilter(acceptFilter);

        // The first decisive filter is DENY, so ACCEPT must never be consulted
        FilterReply decision = attachable.getFilterChainDecision(new Object());
        assertEquals(FilterReply.DENY, decision);
    }
}
