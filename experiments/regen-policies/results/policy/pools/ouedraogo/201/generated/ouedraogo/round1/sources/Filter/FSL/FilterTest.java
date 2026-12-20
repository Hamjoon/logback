package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class FilterTest {

    /**
     * A minimal concrete implementation of {@link Filter} used only for testing the
     * non‑abstract behaviour (lifecycle and name handling) of the base class.
     */
    private static class DummyFilter extends Filter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // For the purpose of these tests the decision is irrelevant;
            // we simply return NEUTRAL.
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void testInitialState() {
        DummyFilter filter = new DummyFilter();

        // By default a newly created filter must not be started
        assertFalse("Filter should not be started initially", filter.isStarted());

        // Name is not set by default
        assertNull("Filter name should be null initially", filter.getName());
    }

    @Test
    public void testStartStopLifecycle() {
        DummyFilter filter = new DummyFilter();

        // start() should switch the flag to true
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // calling start() again must keep it started (idempotent)
        filter.start();
        assertTrue("Filter should stay started after a second start()", filter.isStarted());

        // stop() must reset the flag to false
        filter.stop();
        assertFalse("Filter should not be started after stop()", filter.isStarted());

        // stop() again must remain false (idempotent)
        filter.stop();
        assertFalse("Filter should stay stopped after a second stop()", filter.isStarted());
    }

    @Test
    public void testNameGetterSetter() {
        DummyFilter filter = new DummyFilter();

        // set a regular name
        filter.setName("myFilter");
        assertEquals("myFilter", filter.getName());

        // change the name to another value
        filter.setName("anotherName");
        assertEquals("anotherName", filter.getName());

        // set name to empty string
        filter.setName("");
        assertEquals("", filter.getName());

        // set name to null – getter should return null
        filter.setName(null);
        assertNull(filter.getName());
    }

    @Test
    public void testNameIsIndependentOfLifecycle() {
        DummyFilter filter = new DummyFilter();

        filter.setName("loner");
        filter.start();
        assertTrue(filter.isStarted());
        assertEquals("loner", filter.getName());

        filter.stop();
        assertFalse(filter.isStarted());
        // name must stay unchanged after stop
        assertEquals("loner", filter.getName());
    }

    @Test
    public void testDecideMethodIsInvoked() {
        // Create a filter that returns a known reply so we can verify the call.
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Return ACCEPT when the event equals the string "accept",
                // otherwise return DENY.
                return "accept".equals(event) ? FilterReply.ACCEPT : FilterReply.DENY;
            }
        };

        // Verify behaviour for different inputs
        assertEquals(FilterReply.ACCEPT, filter.decide("accept"));
        assertEquals(FilterReply.DENY, filter.decide("reject"));
        assertEquals(FilterReply.DENY, filter.decide(null));
    }

    @Test
    public void testLifecycleAndDecideTogether() {
        DummyFilter filter = new DummyFilter();

        // The filter is not started yet – decide should still be callable
        assertFalse(filter.isStarted());
        assertEquals(FilterReply.NEUTRAL, filter.decide(new Object()));

        // After start, behaviour of decide does not change (base class does not interfere)
        filter.start();
        assertTrue(filter.isStarted());
        assertEquals(FilterReply.NEUTRAL, filter.decide(new Object()));
    }
}
