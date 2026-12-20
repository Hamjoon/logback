package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class FilterTest {

    /**
     * Simple concrete implementation of the abstract {@link Filter} class.
     * It decides based on the content of the supplied {@link String}:
     * <ul>
     *   <li>"accept" → {@link FilterReply#ACCEPT}</li>
     *   <li>"deny"   → {@link FilterReply#DENY}</li>
     *   <li>any other value (including {@code null}) → {@link FilterReply#NEUTRAL}</li>
     * </ul>
     */
    private static class StringFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            if ("accept".equals(event)) {
                return FilterReply.ACCEPT;
            }
            if ("deny".equals(event)) {
                return FilterReply.DENY;
            }
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void testLifecycleMethods() {
        StringFilter filter = new StringFilter();

        // initially the filter is not started
        assertFalse("Filter should be stopped initially", filter.isStarted());

        // start the filter
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // starting again must keep it started (idempotent)
        filter.start();
        assertTrue("Filter should remain started after a second start()", filter.isStarted());

        // stop the filter
        filter.stop();
        assertFalse("Filter should be stopped after stop()", filter.isStarted());

        // stopping again must keep it stopped (idempotent)
        filter.stop();
        assertFalse("Filter should remain stopped after a second stop()", filter.isStarted());
    }

    @Test
    public void testNameProperty() {
        StringFilter filter = new StringFilter();

        // default name is null
        assertNull("Default name should be null", filter.getName());

        // set a non‑null name
        filter.setName("myFilter");
        assertEquals("myFilter", filter.getName());

        // change the name
        filter.setName("anotherName");
        assertEquals("anotherName", filter.getName());

        // set name back to null
        filter.setName(null);
        assertNull("Name should be null after setting to null", filter.getName());
    }

    @Test
    public void testDecideAccept() {
        StringFilter filter = new StringFilter();
        FilterReply reply = filter.decide("accept");
        assertEquals("Event \"accept\" must yield ACCEPT", FilterReply.ACCEPT, reply);
    }

    @Test
    public void testDecideDeny() {
        StringFilter filter = new StringFilter();
        FilterReply reply = filter.decide("deny");
        assertEquals("Event \"deny\" must yield DENY", FilterReply.DENY, reply);
    }

    @Test
    public void testDecideNeutralForOtherValues() {
        StringFilter filter = new StringFilter();

        // arbitrary string not handled specially
        assertEquals(FilterReply.NEUTRAL, filter.decide("something else"));

        // empty string
        assertEquals(FilterReply.NEUTRAL, filter.decide(""));

        // null event
        assertEquals(FilterReply.NEUTRAL, filter.decide(null));
    }

    @Test
    public void testLifecycleDoesNotAffectDecision() {
        StringFilter filter = new StringFilter();

        // Not started – decision should still work
        assertFalse(filter.isStarted());
        assertEquals(FilterReply.ACCEPT, filter.decide("accept"));

        // Start the filter and verify the same decision
        filter.start();
        assertTrue(filter.isStarted());
        assertEquals(FilterReply.ACCEPT, filter.decide("accept"));

        // Stop the filter and verify decision again
        filter.stop();
        assertFalse(filter.isStarted());
        assertEquals(FilterReply.ACCEPT, filter.decide("accept"));
    }
}
