/**
 * ###Test START##
 */
package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class FilterTest {

    /** Simple concrete filter used for testing the abstract class. */
    private static class TestFilter extends Filter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // For the purpose of the test we accept any event (including null)
            return FilterReply.NEUTRAL;
        }
    }

    /** Helper factory – creates a fresh filter for each test. */
    private TestFilter createFilter() {
        return new TestFilter();
    }

    /* ---------------------------------------------------------------------- */
    /*  Basic lifecycle tests                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultNotStarted() {
        TestFilter f = createFilter();
        assertFalse("Filter should not be started by default", f.isStarted());
    }

    @Test
    public void testStartSetsStartedFlag() {
        TestFilter f = createFilter();
        f.start();
        assertTrue("Filter.start() must set started flag", f.isStarted());
    }

    @Test
    public void testStopClearsStartedFlag() {
        TestFilter f = createFilter();
        f.start();
        f.stop();
        assertFalse("Filter.stop() must clear started flag", f.isStarted());
    }

    @Test
    public void testMultipleStartCallsIdempotent() {
        TestFilter f = createFilter();
        f.start();
        f.start();               // second call – should stay started
        assertTrue("Multiple start() calls must keep filter started", f.isStarted());
    }

    @Test
    public void testStopBeforeStartDoesNotThrow() {
        TestFilter f = createFilter();
        // No exception should be thrown; state stays false
        f.stop();
        assertFalse("Calling stop() before start() must leave filter not started", f.isStarted());
    }

    @Test
    public void testStartStopStartSequence() {
        TestFilter f = createFilter();
        f.start();
        assertTrue(f.isStarted());
        f.stop();
        assertFalse(f.isStarted());
        f.start();
        assertTrue(f.isStarted());
    }

    /* ---------------------------------------------------------------------- */
    /*  Name getter / setter tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetNameReturnsNullByDefault() {
        TestFilter f = createFilter();
        assertNull("Name should be null before being set", f.getName());
    }

    @Test
    public void testSetNameAndGetName() {
        TestFilter f = createFilter();
        String expected = "myFilter";
        f.setName(expected);
        assertEquals("Getter should return the name that was set", expected, f.getName());
    }

    @Test
    public void testSetNameToNull() {
        TestFilter f = createFilter();
        f.setName(null);
        assertNull("Getter should return null after setting name to null", f.getName());
    }

    @Test
    public void testSetNameToEmptyString() {
        TestFilter f = createFilter();
        f.setName("");
        assertEquals("Getter should return empty string after setting it", "", f.getName());
    }

    /* ---------------------------------------------------------------------- */
    /*  decide(E) tests                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDecideReturnsNeutralForNonNullEvent() {
        TestFilter f = createFilter();
        Object dummyEvent = new Object();
        assertEquals("decide() must return NEUTRAL for any non‑null event",
                     FilterReply.NEUTRAL, f.decide(dummyEvent));
    }

    @Test
    public void testDecideHandlesNullEventGracefully() {
        TestFilter f = createFilter();
        // The concrete implementation returns NEUTRAL even for null
        assertEquals("decide() must handle null event and return NEUTRAL",
                     FilterReply.NEUTRAL, f.decide(null));
    }
}

/**
 * ###Test END##
 */
