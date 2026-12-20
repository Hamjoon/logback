package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class FilterTest {

    /**
     * Simple concrete implementation of the abstract {@link Filter} class
     * used solely for testing the behaviour of the base class.
     */
    private static class TestFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            if (event == null) {
                throw new NullPointerException("event is null");
            }
            if (event.isEmpty()) {
                return FilterReply.DENY;
            }
            if ("accept".equalsIgnoreCase(event)) {
                return FilterReply.ACCEPT;
            }
            return FilterReply.NEUTRAL;
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  1.  Public methods of Filter<E> (as extracted from the source)        */
    /* ---------------------------------------------------------------------- */
    // public void start()
    // public boolean isStarted()
    // public void stop()
    // public abstract FilterReply decide(E event)
    // public String getName()
    // public void setName(String name)

    /* ---------------------------------------------------------------------- */
    /*  2.  Basic functionality tests                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void start_shouldMarkFilterAsStarted() {
        TestFilter filter = new TestFilter();
        assertFalse("Filter must be stopped initially", filter.isStarted());

        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());
    }

    @Test
    public void stop_shouldMarkFilterAsStopped() {
        TestFilter filter = new TestFilter();
        filter.start();                     // make sure it is started first
        assertTrue(filter.isStarted());

        filter.stop();
        assertFalse("Filter should be stopped after stop()", filter.isStarted());
    }

    @Test
    public void start_andStop_idempotentBehaviour() {
        TestFilter filter = new TestFilter();

        // multiple starts – state stays started
        filter.start();
        filter.start();
        assertTrue(filter.isStarted());

        // multiple stops – state stays stopped
        filter.stop();
        filter.stop();
        assertFalse(filter.isStarted());
    }

    @Test
    public void nameGetterSetter_behaviour() {
        TestFilter filter = new TestFilter();

        // default name is null
        assertNull(filter.getName());

        // set a regular name
        filter.setName("myFilter");
        assertEquals("myFilter", filter.getName());

        // set name to null – should be allowed
        filter.setName(null);
        assertNull(filter.getName());
    }

    @Test
    public void decide_emptyString_returnsDeny() {
        TestFilter filter = new TestFilter();
        assertEquals(FilterReply.DENY, filter.decide(""));
    }

    @Test
    public void decide_acceptString_returnsAccept() {
        TestFilter filter = new TestFilter();
        assertEquals(FilterReply.ACCEPT, filter.decide("accept"));
        // case‑insensitivity check
        assertEquals(FilterReply.ACCEPT, filter.decide("AcCePt"));
    }

    @Test
    public void decide_otherString_returnsNeutral() {
        TestFilter filter = new TestFilter();
        assertEquals(FilterReply.NEUTRAL, filter.decide("something else"));
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  Edge‑case / exception tests                                      */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void decide_nullEvent_throwsNullPointerException() {
        TestFilter filter = new TestFilter();
        filter.decide(null);
    }

    @Test
    public void start_stop_sequence_preservesCorrectState() {
        TestFilter filter = new TestFilter();

        // start → stop → start → stop
        filter.start();
        assertTrue(filter.isStarted());

        filter.stop();
        assertFalse(filter.isStarted());

        filter.start();
        assertTrue(filter.isStarted());

        filter.stop();
        assertFalse(filter.isStarted());
    }
}
