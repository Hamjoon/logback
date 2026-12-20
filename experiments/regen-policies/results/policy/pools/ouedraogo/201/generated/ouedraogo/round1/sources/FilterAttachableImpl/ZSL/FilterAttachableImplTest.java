package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.util.COWArrayList;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FilterAttachableImplTest {

    /**
     * Simple concrete Filter that always returns the supplied reply.
     */
    private static class ConstantFilter extends Filter<String> {
        private final FilterReply reply;

        ConstantFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            // The event is not used – we only return the constant reply.
            return reply;
        }
    }

    @Test
    public void testAddAndGetCopyOfAttachedFiltersList() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // initially empty
        List<Filter<String>> copy0 = attachable.getCopyOfAttachedFiltersList();
        assertTrue("Initial copy should be empty", copy0.isEmpty());

        // add three filters
        ConstantFilter f1 = new ConstantFilter(FilterReply.NEUTRAL);
        ConstantFilter f2 = new ConstantFilter(FilterReply.ACCEPT);
        ConstantFilter f3 = new ConstantFilter(FilterReply.DENY);

        attachable.addFilter(f1);
        attachable.addFilter(f2);
        attachable.addFilter(f3);

        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
        assertThat(copy, hasSize(3));
        // Verify order preservation
        assertSame("First filter should be f1", f1, copy.get(0));
        assertSame("Second filter should be f2", f2, copy.get(1));
        assertSame("Third filter should be f3", f3, copy.get(2));

        // Modifying the returned copy must not affect the internal list
        copy.remove(0);
        assertThat("Internal list size should stay 3 after external modification", 
                attachable.getCopyOfAttachedFiltersList(), hasSize(3));
    }

    @Test
    public void testClearAllFilters() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new ConstantFilter(FilterReply.ACCEPT));
        attachable.addFilter(new ConstantFilter(FilterReply.DENY));

        assertThat(attachable.getCopyOfAttachedFiltersList(), hasSize(2));

        attachable.clearAllFilters();

        List<Filter<String>> afterClear = attachable.getCopyOfAttachedFiltersList();
        assertTrue("After clearAllFilters the list must be empty", afterClear.isEmpty());
    }

    @Test
    public void testGetFilterChainDecision_NoFilters_ReturnsNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        FilterReply decision = attachable.getFilterChainDecision("any-event");
        assertEquals("When no filters are attached, decision must be NEUTRAL", 
                FilterReply.NEUTRAL, decision);
    }

    @Test
    public void testGetFilterChainDecision_FirstAcceptStopsIteration() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // First filter ACCEPT, second filter DENY – second must never be consulted
        ConstantFilter acceptFilter = new ConstantFilter(FilterReply.ACCEPT) {
            @Override
            public FilterReply decide(String event) {
                // verify that this method is indeed called
                return super.decide(event);
            }
        };
        ConstantFilter denyFilter = new ConstantFilter(FilterReply.DENY) {
            @Override
            public FilterReply decide(String event) {
                fail("Second filter should not be consulted after ACCEPT");
                return super.decide(event);
            }
        };

        attachable.addFilter(acceptFilter);
        attachable.addFilter(denyFilter);

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.ACCEPT, decision);
    }

    @Test
    public void testGetFilterChainDecision_FirstDenyStopsIteration() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        ConstantFilter denyFilter = new ConstantFilter(FilterReply.DENY);
        ConstantFilter neutralFilter = new ConstantFilter(FilterReply.NEUTRAL) {
            @Override
            public FilterReply decide(String event) {
                fail("Neutral filter should not be consulted after DENY");
                return super.decide(event);
            }
        };

        attachable.addFilter(denyFilter);
        attachable.addFilter(neutralFilter);

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.DENY, decision);
    }

    @Test
    public void testGetFilterChainDecision_AllNeutral_ReturnsNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new ConstantFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new ConstantFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new ConstantFilter(FilterReply.NEUTRAL));

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.NEUTRAL, decision);
    }

    @Test
    public void testGetFilterChainDecision_MixedNeutralThenAccept() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new ConstantFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new ConstantFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new ConstantFilter(FilterReply.ACCEPT));
        // any following filter must be ignored
        ConstantFilter laterDeny = new ConstantFilter(FilterReply.DENY) {
            @Override
            public FilterReply decide(String event) {
                fail("Filter after ACCEPT should not be consulted");
                return super.decide(event);
            }
        };
        attachable.addFilter(laterDeny);

        FilterReply decision = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.ACCEPT, decision);
    }

    @Test
    public void testCopyIsIndependentFromInternalStateAfterAdd() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        ConstantFilter first = new ConstantFilter(FilterReply.NEUTRAL);
        attachable.addFilter(first);

        List<Filter<String>> copy1 = attachable.getCopyOfAttachedFiltersList();
        assertThat(copy1, hasSize(1));

        // Add another filter after obtaining the copy
        ConstantFilter second = new ConstantFilter(FilterReply.ACCEPT);
        attachable.addFilter(second);

        // The previously obtained copy must still contain only the first filter
        assertThat(copy1, hasSize(1));
        assertSame(first, copy1.get(0));

        // A fresh copy reflects the new state
        List<Filter<String>> copy2 = attachable.getCopyOfAttachedFiltersList();
        assertThat(copy2, hasSize(2));
        assertSame(second, copy2.get(1));
    }
}
