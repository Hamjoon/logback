package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class FilterTest {

    /**
     * Simple concrete implementation of the abstract {@link Filter} class.
     * The {@code decide} method returns different {@link FilterReply}s based on
     * the supplied string value.
     */
    private static class TestFilter extends Filter<String> {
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

    /**
     * Verify the LifeCycle contract: start, stop and isStarted behave as
     * expected, even when invoked multiple times or in unexpected order.
     */
    @Test
    public void testLifecycleStartStop() {
        TestFilter filter = new TestFilter();

        // initially the filter must not be started
        assertFalse("Filter should be stopped initially", filter.isStarted());

        // start once
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // start again – should remain started (idempotent)
        filter.start();
        assertTrue("Filter should stay started after a second start()", filter.isStarted());

        // stop
        filter.stop();
        assertFalse("Filter should be stopped after stop()", filter.isStarted());

        // stop again – should stay stopped (idempotent)
        filter.stop();
        assertFalse("Filter should stay stopped after a second stop()", filter.isStarted());
    }

    /**
     * Test the {@code name} property – default value, setting to a regular
     * string, to {@code null}, and to an empty string.
     */
    @Test
    public void testNameProperty() {
        TestFilter filter = new TestFilter();

        // default name is null
        assertNull("Default name should be null", filter.getName());

        // set a regular name
        String name = "MyFilter";
        filter.setName(name);
        assertEquals("Name should be set correctly", name, filter.getName());

        // change name to another value
        String anotherName = "AnotherFilter";
        filter.setName(anotherName);
        assertEquals("Name should be updated correctly", anotherName, filter.getName());

        // set name to null
        filter.setName(null);
        assertNull("Name should become null after setting null", filter.getName());

        // set name to empty string
        filter.setName("");
        assertEquals("Name should be empty string after setting \"\"", "", filter.getName());
    }

    /**
     * Ensure that the {@code decide} implementation works for the three
     * possible {@link FilterReply} values and that it is independent of the
     * LifeCycle state.
     */
    @Test
    public void testDecideLogic() {
        TestFilter filter = new TestFilter();

        // The filter's decide method must return ACCEPT for "accept"
        assertEquals("Decide should return ACCEPT for 'accept'",
                FilterReply.ACCEPT, filter.decide("accept"));

        // The filter's decide method must return DENY for "deny"
        assertEquals("Decide should return DENY for 'deny'",
                FilterReply.DENY, filter.decide("deny"));

        // Any other value should yield NEUTRAL
        assertEquals("Decide should return NEUTRAL for unknown event",
                FilterReply.NEUTRAL, filter.decide("something-else"));
        assertEquals("Decide should return NEUTRAL for null event",
                FilterReply.NEUTRAL, filter.decide(null));

        // Lifecycle state should not affect decide()
        filter.start();
        assertEquals("Decide should still return ACCEPT when started",
                FilterReply.ACCEPT, filter.decide("accept"));
        filter.stop();
        assertEquals("Decide should still return DENY when stopped",
                FilterReply.DENY, filter.decide("deny"));
    }

    /**
     * Verify that the concrete filter indeed extends {@link ContextAwareBase}
     * and implements {@link LifeCycle}. This is a compile‑time guarantee but
     * we assert it at runtime for completeness.
     */
    @Test
    public void testInheritanceAndInterfaceImplementation() {
        TestFilter filter = new TestFilter();

        assertTrue("Filter should be instance of ContextAwareBase",
                filter instanceof ContextAwareBase);
        assertTrue("Filter should implement LifeCycle",
                filter instanceof LifeCycle);
    }

    /**
     * Edge case: ensure that calling {@code setName} with a string that
     * contains whitespace or special characters does not break the getter.
     */
    @Test
    public void testNameWithSpecialCharacters() {
        TestFilter filter = new TestFilter();

        String specialName = "  \t\n\r\f!@#$%^&*()_+-=[]{}|;':\",.<>/?";
        filter.setName(specialName);
        assertEquals("Name with special characters should be preserved",
                specialName, filter.getName());
    }
}
