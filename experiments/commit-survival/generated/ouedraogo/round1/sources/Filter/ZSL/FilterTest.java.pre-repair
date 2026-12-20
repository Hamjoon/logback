package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class FilterTest {

    /**
     * A simple concrete implementation of the abstract {@link Filter} class
     * used for exercising the non‑abstract behaviour.
     */
    private static class TestFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            if (event == null) {
                return FilterReply.NEUTRAL;
            }
            switch (event) {
                case "accept":
                    return FilterReply.ACCEPT;
                case "deny":
                    return FilterReply.DENY;
                default:
                    return FilterReply.NEUTRAL;
            }
        }
    }

    @Test
    public void testLifecycleStartStop() {
        TestFilter filter = new TestFilter();

        // initially not started
        assertFalse("Filter should not be started before start()", filter.isStarted());

        // start and verify
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // start again – should stay started
        filter.start();
        assertTrue("Filter should remain started after a second start()", filter.isStarted());

        // stop and verify
        filter.stop();
        assertFalse("Filter should not be started after stop()", filter.isStarted());
    }

    @Test
    public void testNameGetterSetter() {
        TestFilter filter = new TestFilter();

        // default name is null
        assertNull("Default name should be null", filter.getName());

        // set a non‑null name
        String name = "MyFilter";
        filter.setName(name);
        assertEquals("Getter should return the name that was set", name, filter.getName());

        // change the name to another value
        String newName = "AnotherFilter";
        filter.setName(newName);
        assertEquals("Getter should reflect the updated name", newName, filter.getName());

        // set name back to null
        filter.setName(null);
        assertNull("Name should be null after setting null", filter.getName());
    }

    @Test
    public void testDecideLogic() {
        TestFilter filter = new TestFilter();

        // Accept case
        assertEquals("Event \"accept\" should yield ACCEPT",
                FilterReply.ACCEPT, filter.decide("accept"));

        // Deny case
        assertEquals("Event \"deny\" should yield DENY",
                FilterReply.DENY, filter.decide("deny"));

        // Neutral case – any other string
        assertEquals("Event \"something else\" should yield NEUTRAL",
                FilterReply.NEUTRAL, filter.decide("something else"));

        // Neutral case – null event
        assertEquals("Null event should yield NEUTRAL",
                FilterReply.NEUTRAL, filter.decide(null));
    }

    @Test
    public void testDecideIsIndependentOfLifecycle() {
        TestFilter filter = new TestFilter();

        // not started yet – decide should still work
        assertEquals(FilterReply.NEUTRAL, filter.decide("unknown"));

        // start the filter – decide should give same result
        filter.start();
        assertTrue("Filter must be started", filter.isStarted());
        assertEquals(FilterReply.NEUTRAL, filter.decide("unknown"));

        // stop the filter – decide still works
        filter.stop();
        assertFalse("Filter must be stopped", filter.isStarted());
        assertEquals(FilterReply.NEUTRAL, filter.decide("unknown"));
    }

    @Test
    public void testIsStartedImplementsLifeCycleInterface() {
        // Verify that the class truly implements LifeCycle
        TestFilter filter = new TestFilter();
        assertTrue("Filter should be an instance of LifeCycle", filter instanceof LifeCycle);
    }
}
