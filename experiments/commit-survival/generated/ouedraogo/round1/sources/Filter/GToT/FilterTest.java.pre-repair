package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class FilterTest {

    /**
     * Minimal concrete implementation of the abstract Filter class.
     * It decides based on simple string content:
     *   - contains "accept" → ACCEPT
     *   - contains "deny"   → DENY
     *   - otherwise        → NEUTRAL
     *   - null event       → NEUTRAL
     */
    private static class StringFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            if (event == null) {
                return FilterReply.NEUTRAL;
            }
            if (event.contains("accept")) {
                return FilterReply.ACCEPT;
            }
            if (event.contains("deny")) {
                return FilterReply.DENY;
            }
            return FilterReply.NEUTRAL;
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Basic lifecycle tests                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testInitialState_isStartedFalse() {
        Filter<String> filter = new StringFilter();
        assertFalse("Filter should not be started initially", filter.isStarted());
    }

    @Test
    public void testStart_setsStartedTrue() {
        Filter<String> filter = new StringFilter();
        filter.start();
        assertTrue("Filter.start() must set started flag to true", filter.isStarted());
    }

    @Test
    public void testStop_resetsStartedFalse() {
        Filter<String> filter = new StringFilter();
        filter.start();
        filter.stop();
        assertFalse("Filter.stop() must reset started flag to false", filter.isStarted());
    }

    @Test
    public void testStart_idempotent() {
        Filter<String> filter = new StringFilter();
        filter.start();
        filter.start(); // second call should leave the flag true
        assertTrue(filter.isStarted());
    }

    @Test
    public void testStop_idempotent() {
        Filter<String> filter = new StringFilter();
        filter.stop(); // stopping before start – should stay false
        assertFalse(filter.isStarted());
        filter.stop(); // second stop – still false
        assertFalse(filter.isStarted());
    }

    @Test
    public void testMultipleStartStopSequence() {
        Filter<String> filter = new StringFilter();
        filter.start();
        assertTrue(filter.isStarted());
        filter.stop();
        assertFalse(filter.isStarted());
        filter.start();
        assertTrue(filter.isStarted());
        filter.stop();
        assertFalse(filter.isStarted());
    }

    /* ---------------------------------------------------------------------- */
    /*  Name getter / setter tests                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetAndGetName() {
        Filter<String> filter = new StringFilter();
        String name = "MyFilter";
        filter.setName(name);
        assertEquals(name, filter.getName());
    }

    @Test
    public void testSetName_null() {
        Filter<String> filter = new StringFilter();
        filter.setName(null);
        assertNull(filter.getName());
    }

    @Test
    public void testSetName_emptyString() {
        Filter<String> filter = new StringFilter();
        filter.setName("");
        assertEquals("", filter.getName());
    }

    @Test
    public void testReassignName() {
        Filter<String> filter = new StringFilter();
        filter.setName("First");
        assertEquals("First", filter.getName());
        filter.setName("Second");
        assertEquals("Second", filter.getName());
        filter.setName(null);
        assertNull(filter.getName());
    }

    /* ---------------------------------------------------------------------- */
    /*  decide(...) tests – covering normal and edge cases                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDecide_accept() {
        Filter<String> filter = new StringFilter();
        FilterReply reply = filter.decide("please accept this message");
        assertEquals(FilterReply.ACCEPT, reply);
    }

    @Test
    public void testDecide_deny() {
        Filter<String> filter = new StringFilter();
        FilterReply reply = filter.decide("please deny this message");
        assertEquals(FilterReply.DENY, reply);
    }

    @Test
    public void testDecide_neutral() {
        Filter<String> filter = new StringFilter();
        FilterReply reply = filter.decide("nothing special here");
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testDecide_nullEvent() {
        Filter<String> filter = new StringFilter();
        FilterReply reply = filter.decide(null);
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testDecide_emptyString() {
        Filter<String> filter = new StringFilter();
        FilterReply reply = filter.decide("");
        assertEquals(FilterReply.NEUTRAL, reply);
    }
}
