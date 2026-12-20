package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link Filter}.
 *
 * <p>Since {@link Filter} is abstract we create a minimal concrete
 * implementation {@code SimpleFilter} that returns {@link FilterReply#NEUTRAL}
 * for any event (including {@code null}). This allows us to exercise the
 * non‑abstract behaviour of the base class (life‑cycle handling and the
 * name property) without having to rely on external mocking frameworks.</p>
 */
public class FilterTest {

    /**
     * Minimal concrete subclass of {@link Filter} used only for testing the
     * inherited functionality. The {@code decide} method simply returns
     * {@link FilterReply#NEUTRAL} for any input.
     */
    private static class SimpleFilter extends Filter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // Accept null events – the base class does not specify any
            // restriction, so we treat it as neutral.
            return FilterReply.NEUTRAL;
        }
    }

    /* -------------------------------------------------------------------- */
    /*  1.  Public API extraction                                            */
    /* -------------------------------------------------------------------- */
    // The public methods of Filter<E> are:
    //   void start()
    //   boolean isStarted()
    //   void stop()
    //   FilterReply decide(E event)          // abstract
    //   String getName()
    //   void setName(String name)

    /* -------------------------------------------------------------------- */
    /*  2.  Basic functionality tests                                      */
    /* -------------------------------------------------------------------- */

    @Test
    public void testStartSetsStartedFlag() {
        SimpleFilter filter = new SimpleFilter();
        assertFalse("Filter should not be started initially", filter.isStarted());
        filter.start();
        assertTrue("Filter.start() must set started flag to true", filter.isStarted());
    }

    @Test
    public void testStopResetsStartedFlag() {
        SimpleFilter filter = new SimpleFilter();
        filter.start();
        assertTrue(filter.isStarted());
        filter.stop();
        assertFalse("Filter.stop() must reset started flag to false", filter.isStarted());
    }

    @Test
    public void testStartIsIdempotent() {
        SimpleFilter filter = new SimpleFilter();
        filter.start();
        assertTrue(filter.isStarted());
        // second start should leave the flag true and not throw
        filter.start();
        assertTrue(filter.isStarted());
    }

    @Test
    public void testStopIsIdempotent() {
        SimpleFilter filter = new SimpleFilter();
        // stopping before start must simply keep the flag false
        filter.stop();
        assertFalse(filter.isStarted());
        filter.start();
        filter.stop();
        assertFalse(filter.isStarted());
        // second stop should keep flag false
        filter.stop();
        assertFalse(filter.isStarted());
    }

    @Test
    public void testGetSetNameNormal() {
        SimpleFilter filter = new SimpleFilter();
        assertNull("Name should be null before being set", filter.getName());
        String name = "MyTestFilter";
        filter.setName(name);
        assertEquals(name, filter.getName());
    }

    @Test
    public void testSetNameToEmptyString() {
        SimpleFilter filter = new SimpleFilter();
        filter.setName("");
        assertEquals("Empty string should be accepted as a name", "", filter.getName());
    }

    @Test
    public void testSetNameToNull() {
        SimpleFilter filter = new SimpleFilter();
        filter.setName(null);
        assertNull("Setting name to null should result in a null name", filter.getName());
    }

    @Test
    public void testDecideReturnsNeutralForAnyObject() {
        SimpleFilter filter = new SimpleFilter();
        Object event = new Object();
        assertEquals(FilterReply.NEUTRAL, filter.decide(event));
    }

    @Test
    public void testDecideReturnsNeutralForNullEvent() {
        SimpleFilter filter = new SimpleFilter();
        assertEquals(FilterReply.NEUTRAL, filter.decide(null));
    }

    /* -------------------------------------------------------------------- */
    /*  3.  Edge‑case & exception scenarios                                 */
    /* -------------------------------------------------------------------- */

    @Test
    public void testLifecycleSequenceMultipleCycles() {
        SimpleFilter filter = new SimpleFilter();

        // Cycle 1
        filter.start();
        assertTrue(filter.isStarted());
        filter.stop();
        assertFalse(filter.isStarted());

        // Cycle 2
        filter.start();
        assertTrue(filter.isStarted());
        filter.stop();
        assertFalse(filter.isStarted());

        // Cycle 3 – start without stop
        filter.start();
        assertTrue(filter.isStarted());
    }

    @Test
    public void testNameChangeAfterStart() {
        SimpleFilter filter = new SimpleFilter();
        filter.start();
        assertTrue(filter.isStarted());

        String firstName = "First";
        filter.setName(firstName);
        assertEquals(firstName, filter.getName());

        String secondName = "Second";
        filter.setName(secondName);
        assertEquals(secondName, filter.getName());
    }

    @Test
    public void testStartDoesNotAffectName() {
        SimpleFilter filter = new SimpleFilter();
        String name = "LonelyFilter";
        filter.setName(name);
        filter.start();
        assertEquals("Calling start() must not change the name property", name, filter.getName());
    }

    @Test
    public void testStopDoesNotAffectName() {
        SimpleFilter filter = new SimpleFilter();
        String name = "Stopper";
        filter.setName(name);
        filter.stop();
        assertEquals("Calling stop() must not change the name property", name, filter.getName());
    }

    /* -------------------------------------------------------------------- */
    /*  4.  Summary – all public behaviour covered                           */
    /* -------------------------------------------------------------------- */
    // The above tests collectively verify:
    //   • Life‑cycle start/stop/isStarted semantics, including idempotency.
    //   • Proper handling of the optional name property (null, empty, changes).
    //   • The abstract decide method works for concrete subclasses and
    //     gracefully handles null events.
}
