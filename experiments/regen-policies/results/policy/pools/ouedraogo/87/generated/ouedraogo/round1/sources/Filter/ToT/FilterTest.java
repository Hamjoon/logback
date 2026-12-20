package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class FilterTest {

    /**
     * Simple concrete implementation of {@link Filter} for testing purposes.
     * It decides based on the content of the supplied {@link String}:
     * <ul>
     *   <li>If the string equals "accept" → {@link FilterReply#ACCEPT}</li>
     *   <li>If the string equals "deny"   → {@link FilterReply#DENY}</li>
     *   <li>Otherwise                     → {@link FilterReply#NEUTRAL}</li>
     * </ul>
     */
    private static class StringFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            if ("accept".equals(event)) {
                return FilterReply.ACCEPT;
            } else if ("deny".equals(event)) {
                return FilterReply.DENY;
            } else {
                return FilterReply.NEUTRAL;
            }
        }
    }

    /**
     * Verify the LifeCycle contract: start(), stop() and isStarted().
     */
    @Test
    public void testLifeCycleStartStop() {
        StringFilter filter = new StringFilter();

        // initially not started
        assertFalse("Filter should not be started initially", filter.isStarted());

        // start once
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // start again – should stay started
        filter.start();
        assertTrue("Filter should remain started after second start()", filter.isStarted());

        // stop
        filter.stop();
        assertFalse("Filter should not be started after stop()", filter.isStarted());

        // stop again – should stay stopped
        filter.stop();
        assertFalse("Filter should remain stopped after second stop()", filter.isStarted());
    }

    /**
     * Verify that the filter implements the LifeCycle interface.
     */
    @Test
    public void testImplementsLifeCycle() {
        StringFilter filter = new StringFilter();
        assertTrue("Filter must implement LifeCycle", filter instanceof LifeCycle);
    }

    /**
     * Test the name property (getter / setter) including null handling.
     */
    @Test
    public void testNameProperty() {
        StringFilter filter = new StringFilter();

        // default name is null
        assertNull("Default name should be null", filter.getName());

        // set a non‑null name
        String name = "myFilter";
        filter.setName(name);
        assertEquals("Getter should return the name that was set", name, filter.getName());

        // set name to null again
        filter.setName(null);
        assertNull("Name should be null after setting null", filter.getName());
    }

    /**
     * Verify the abstract {@code decide} method works as expected for the concrete subclass.
     */
    @Test
    public void testDecideLogic() {
        StringFilter filter = new StringFilter();

        assertEquals("String \"accept\" should map to ACCEPT",
                FilterReply.ACCEPT, filter.decide("accept"));

        assertEquals("String \"deny\" should map to DENY",
                FilterReply.DENY, filter.decide("deny"));

        assertEquals("Any other string should map to NEUTRAL",
                FilterReply.NEUTRAL, filter.decide("something else"));
    }

    /**
     * Edge case: decide with a {@code null} event.
     * Our concrete implementation does not explicitly handle null, so it should
     * fall through to the NEUTRAL branch.
     */
    @Test
    public void testDecideWithNullEvent() {
        StringFilter filter = new StringFilter();
        assertEquals("null event should be treated as NEUTRAL",
                FilterReply.NEUTRAL, filter.decide(null));
    }

    /**
     * Verify that {@link ContextAwareBase} functionality (inherited) works with a null context.
     * This does not require a concrete {@code Context} implementation; the base class
     * simply stores the reference.
     */
    @Test
    public void testContextAwareBaseWithNullContext() {
        StringFilter filter = new StringFilter();

        // initially no context
        assertNull("Context should be null initially", filter.getContext());

        // set null explicitly
        filter.setContext(null);
        assertNull("Context should remain null after setting null", filter.getContext());
    }
}
