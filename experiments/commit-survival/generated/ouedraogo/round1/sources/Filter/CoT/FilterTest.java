package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for the {@link Filter} abstract class.
 *
 * Since {@code Filter} is abstract we create a simple concrete implementation
 * inside the test suite that implements {@link #decide(Object)} with deterministic
 * behaviour based on the supplied event value.
 */
public class FilterTest {

    /**
     * A minimal concrete {@link Filter} implementation used only for testing
     * the non‑abstract behaviour of the base class.
     *
     * <p>The {@code decide} method follows this contract:
     * <ul>
     *   <li>If the event is {@code null} → {@link FilterReply#DENY}</li>
     *   <li>If the event equals the string {@code "accept"} → {@link FilterReply#ACCEPT}</li>
     *   <li>Otherwise → {@link FilterReply#NEUTRAL}</li>
     * </ul>
     */
    private static class TestFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            if (event == null) {
                return FilterReply.DENY;
            }
            if ("accept".equals(event)) {
                return FilterReply.ACCEPT;
            }
            return FilterReply.NEUTRAL;
        }
    }

    // ------------------------------------------------------------------------
    // 1.  Public method signatures extracted from Filter<E>
    // ------------------------------------------------------------------------
    // public void start()
    // public boolean isStarted()
    // public void stop()
    // public abstract FilterReply decide(E event)
    // public String getName()
    // public void setName(String name)

    // ------------------------------------------------------------------------
    // 2.  Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testStartAndIsStarted() {
        TestFilter filter = new TestFilter();
        // initially not started
        assertFalse("Filter should not be started initially", filter.isStarted());

        filter.start();
        assertTrue("Filter should be started after calling start()", filter.isStarted());

        // calling start() again must keep the state true
        filter.start();
        assertTrue("Filter should remain started after repeated start()", filter.isStarted());
    }

    @Test
    public void testStopAndIsStarted() {
        TestFilter filter = new TestFilter();

        // stop without start – should simply set flag to false
        filter.stop();
        assertFalse("Filter should be not started after stop() without prior start()", filter.isStarted());

        // start then stop
        filter.start();
        assertTrue(filter.isStarted());
        filter.stop();
        assertFalse("Filter should be not started after stop()", filter.isStarted());

        // repeated stop should stay false
        filter.stop();
        assertFalse(filter.isStarted());
    }

    @Test
    public void testGetAndSetName() {
        TestFilter filter = new TestFilter();

        // default name is null
        assertNull("Default name should be null", filter.getName());

        filter.setName("myFilter");
        assertEquals("Name should be set correctly", "myFilter", filter.getName());

        // set to empty string
        filter.setName("");
        assertEquals("Empty string name should be stored", "", filter.getName());

        // set to null – allowed, should simply store null
        filter.setName(null);
        assertNull("Name should be null after setting null", filter.getName());
    }

    @Test
    public void testDecideWithVariousEvents() {
        TestFilter filter = new TestFilter();

        // null event → DENY
        assertEquals("Null event should be denied",
                FilterReply.DENY, filter.decide(null));

        // "accept" event → ACCEPT
        assertEquals("\"accept\" event should be accepted",
                FilterReply.ACCEPT, filter.decide("accept"));

        // any other string → NEUTRAL
        assertEquals("Other event should be neutral",
                FilterReply.NEUTRAL, filter.decide("something else"));
    }

    // ------------------------------------------------------------------------
    // 3.  Edge‑case & exception handling tests
    // ------------------------------------------------------------------------

    @Test
    public void testDecideWithEmptyString() {
        TestFilter filter = new TestFilter();

        // Empty string is not "accept" and not null → NEUTRAL
        assertEquals("Empty string should be neutral",
                FilterReply.NEUTRAL, filter.decide(""));
    }

    @Test
    public void testDecideWithWhitespaceString() {
        TestFilter filter = new TestFilter();

        // Whitespace string also falls to NEUTRAL
        assertEquals("Whitespace string should be neutral",
                FilterReply.NEUTRAL, filter.decide("   "));
    }

    @Test
    public void testStartStopSequenceMultipleTimes() {
        TestFilter filter = new TestFilter();

        // Run a start/stop cycle many times to ensure state toggles correctly
        for (int i = 0; i < 5; i++) {
            filter.start();
            assertTrue("Filter should be started on iteration " + i, filter.isStarted());
            filter.stop();
            assertFalse("Filter should be stopped on iteration " + i, filter.isStarted());
        }
    }

    @Test
    public void testSetNameWithLongString() {
        TestFilter filter = new TestFilter();

        String longName = new String(new char[1000]).replace('\0', 'a'); // 1000 'a's
        filter.setName(longName);
        assertThat("Long name should be stored correctly", filter.getName(), is(longName));
    }

    // No explicit exception is thrown by any method in Filter, but we verify that
    // calling the methods with boundary values does not result in unexpected
    // RuntimeExceptions.
    @Test
    public void testNoExceptionDuringNormalUsage() {
        TestFilter filter = new TestFilter();

        try {
            filter.setName("test");
            filter.start();
            filter.decide("accept");
            filter.stop();
        } catch (Exception e) {
            fail("No exception should be thrown during normal usage, but got: " + e);
        }
    }
}
