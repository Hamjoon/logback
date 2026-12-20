package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class FilterAttachableImplTest {

    /**
     * Simple concrete filter used for testing. It always returns the {@link FilterReply}
     * supplied at construction time, regardless of the event.
     */
    private static final class SimpleFilter extends Filter<String> {
        private final FilterReply reply;

        SimpleFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            // The event is ignored – the filter always returns the preset reply.
            return reply;
        }
    }

    @Test
    public void testAddFilterAndCopyList() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        SimpleFilter f1 = new SimpleFilter(FilterReply.NEUTRAL);
        SimpleFilter f2 = new SimpleFilter(FilterReply.ACCEPT);

        attachable.addFilter(f1);
        attachable.addFilter(f2);

        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();

        // The copy must contain the same filters in insertion order
        assertEquals(2, copy.size());
        assertSame(f1, copy.get(0));
        assertSame(f2, copy.get(1));

        // Modifying the copy must not affect the internal list
        copy.clear();
        assertEquals(2, attachable.getCopyOfAttachedFiltersList().size());
    }

    @Test
    public void testClearAllFilters() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new SimpleFilter(FilterReply.DENY));
        attachable.addFilter(new SimpleFilter(FilterReply.ACCEPT));

        assertFalse(attachable.getCopyOfAttachedFiltersList().isEmpty());

        attachable.clearAllFilters();

        assertTrue(attachable.getCopyOfAttachedFiltersList().isEmpty());

        // With no filters the decision must be NEUTRAL
        assertEquals(FilterReply.NEUTRAL, attachable.getFilterChainDecision("any"));
    }

    @Test
    public void testGetFilterChainDecision_FirstDecisionWins() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // Order: NEUTRAL, DENY, ACCEPT
        attachable.addFilter(new SimpleFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new SimpleFilter(FilterReply.DENY));
        attachable.addFilter(new SimpleFilter(FilterReply.ACCEPT));

        // The first non‑NEUTRAL reply is DENY, so DENY must be returned.
        assertEquals(FilterReply.DENY, attachable.getFilterChainDecision("event"));
    }

    @Test
    public void testGetFilterChainDecision_AllNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new SimpleFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new SimpleFilter(FilterReply.NEUTRAL));

        // All filters are neutral → result must be NEUTRAL
        assertEquals(FilterReply.NEUTRAL, attachable.getFilterChainDecision("event"));
    }

    @Test
    public void testGetFilterChainDecision_AcceptWhenNoDeny() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // Order: NEUTRAL, ACCEPT, DENY (DENY should never be consulted)
        attachable.addFilter(new SimpleFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new SimpleFilter(FilterReply.ACCEPT));
        attachable.addFilter(new SimpleFilter(FilterReply.DENY));

        // The first decisive reply is ACCEPT
        assertEquals(FilterReply.ACCEPT, attachable.getFilterChainDecision("event"));
    }

    @Test
    public void testGetFilterChainDecision_WithNullEvent() {
        // Ensure that the implementation does not throw NPE when the event itself is null.
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // The filter simply returns ACCEPT irrespective of the event value.
        attachable.addFilter(new SimpleFilter(FilterReply.ACCEPT));

        assertEquals(FilterReply.ACCEPT, attachable.getFilterChainDecision(null));
    }
}
