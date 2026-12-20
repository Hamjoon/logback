package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link Filter}.
 * <p>
 * A minimal concrete implementation {@code SimpleFilter} is provided
 * inside the test class so that the abstract {@code Filter} can be
 * instantiated and its concrete behaviour verified.
 */
public class FilterTest {

    /**
     * Simple concrete subclass of {@link Filter} used only for testing.
     * It returns {@link FilterReply#NEUTRAL} for any event.
     */
    private static class SimpleFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            // For testing we simply return NEUTRAL regardless of the input.
            return FilterReply.NEUTRAL;
        }
    }

    // -----------------------------------------------------------------------
    //  List of public methods (including inherited signatures)
    // -----------------------------------------------------------------------
    // void start()
    // boolean isStarted()
    // void stop()
    // FilterReply decide(E event)          // abstract, implemented in SimpleFilter
    // String getName()
    // void setName(String name)

    // -----------------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testStartSetsStartedFlag() {
        SimpleFilter filter = new SimpleFilter();
        assertFalse("Filter should not be started initially", filter.isStarted());

        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());
    }

    @Test
    public void testStopClearsStartedFlag() {
        SimpleFilter filter = new SimpleFilter();
        filter.start();
        assertTrue(filter.isStarted());

        filter.stop();
        assertFalse("Filter should not be started after stop()", filter.isStarted());
    }

    @Test
    public void testIsStartedReflectsCurrentState() {
        SimpleFilter filter = new SimpleFilter();

        // initial state
        assertFalse(filter.isStarted());

        // after start
        filter.start();
        assertTrue(filter.isStarted());

        // after stop
        filter.stop();
        assertFalse(filter.isStarted());
    }

    @Test
    public void testGetSetNameNormalUsage() {
        SimpleFilter filter = new SimpleFilter();
        assertNull("Name should be null before being set", filter.getName());

        String testName = "MyFilter";
        filter.setName(testName);
        assertEquals("Name should be returned as set", testName, filter.getName());
    }

    @Test
    public void testDecideReturnsImplementedValue() {
        SimpleFilter filter = new SimpleFilter();
        FilterReply reply = filter.decide("any event");
        assertEquals("Decide should return NEUTRAL as implemented", FilterReply.NEUTRAL, reply);
    }

    // -----------------------------------------------------------------------
    //  Edge‑case and exception handling tests
    // -----------------------------------------------------------------------

    @Test
    public void testSetNameToNull() {
        SimpleFilter filter = new SimpleFilter();
        filter.setName(null);
        assertNull("Setting name to null should result in a null name", filter.getName());
    }

    @Test
    public void testSetNameToEmptyString() {
        SimpleFilter filter = new SimpleFilter();
        filter.setName("");
        assertEquals("Empty string should be stored as name", "", filter.getName());
    }

    @Test
    public void testMultipleStartCallsIdempotent() {
        SimpleFilter filter = new SimpleFilter();
        filter.start();
        assertTrue(filter.isStarted());

        // calling start again must keep the flag true and not throw
        filter.start();
        assertTrue(filter.isStarted());
    }

    @Test
    public void testStopWhenNotStartedDoesNotThrow() {
        SimpleFilter filter = new SimpleFilter();
        assertFalse(filter.isStarted());

        // stop should be safe even if the filter was never started
        filter.stop();
        assertFalse(filter.isStarted());
    }

    @Test
    public void testStartAfterStopResetsState() {
        SimpleFilter filter = new SimpleFilter();

        filter.start();
        assertTrue(filter.isStarted());

        filter.stop();
        assertFalse(filter.isStarted());

        filter.start();
        assertTrue(filter.isStarted());
    }

    @Test
    public void testNamePreservedAcrossLifecycleChanges() {
        SimpleFilter filter = new SimpleFilter();
        String name = "LifecycleFilter";
        filter.setName(name);

        filter.start();
        assertTrue(filter.isStarted());
        assertEquals(name, filter.getName());

        filter.stop();
        assertFalse(filter.isStarted());
        assertEquals(name, filter.getName());
    }

    @Test
    public void testDecideHandlesNullEventGracefully() {
        SimpleFilter filter = new SimpleFilter();
        // Our SimpleFilter does not inspect the event, so null should be fine.
        FilterReply reply = filter.decide(null);
        assertEquals("Decide should return NEUTRAL even for null event", FilterReply.NEUTRAL, reply);
    }
}
