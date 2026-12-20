package ch.qos.logback.core.filter;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link Filter}.
 *
 * <p>The abstract {@code Filter} class is exercised via a simple concrete
 * subclass that works with {@code Integer} events. The tests verify the
 * lifecycle handling, the {@code name} property, and that the abstract
 * {@code decide} method is correctly invoked from the subclass.</p>
 */
public class FilterTest {

    /**
     * A minimal concrete implementation of {@link Filter} that works with
     * {@link Integer} events.  It returns {@code ACCEPT} for even numbers,
     * {@code DENY} for odd numbers, and {@code NEUTRAL} for {@code null}.
     */
    private static class IntegerFilter extends Filter<Integer> {
        @Override
        public FilterReply decide(Integer event) {
            if (event == null) {
                return FilterReply.NEUTRAL;
            }
            return (event % 2 == 0) ? FilterReply.ACCEPT : FilterReply.DENY;
        }
    }

    /** Verify that a newly created filter is not started. */
    @Test
    public void testInitialState() {
        IntegerFilter filter = new IntegerFilter();
        assertFalse("Filter should not be started by default", filter.isStarted());
    }

    /** Verify start/stop lifecycle methods behave as expected. */
    @Test
    public void testLifecycleStartStop() {
        IntegerFilter filter = new IntegerFilter();

        // start the filter
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // calling start() again must keep it started
        filter.start();
        assertTrue("Filter should remain started after a second start()", filter.isStarted());

        // stop the filter
        filter.stop();
        assertFalse("Filter should not be started after stop()", filter.isStarted());

        // stop again should keep it stopped
        filter.stop();
        assertFalse("Filter should remain stopped after a second stop()", filter.isStarted());
    }

    /** Verify that the {@code name} property can be set and retrieved. */
    @Test
    public void testNameGetterSetter() {
        IntegerFilter filter = new IntegerFilter();

        assertNull("Name should be null before being set", filter.getName());

        String testName = "MyTestFilter";
        filter.setName(testName);
        assertEquals("Getter should return the name that was set", testName, filter.getName());

        // change the name and verify again
        String anotherName = "AnotherName";
        filter.setName(anotherName);
        assertEquals("Getter should reflect the updated name", anotherName, filter.getName());
    }

    /** Verify that the concrete implementation of {@code decide} works as intended. */
    @Test
    public void testDecideLogic() {
        IntegerFilter filter = new IntegerFilter();

        // Even number → ACCEPT
        assertEquals("Even numbers should be ACCEPTed",
                FilterReply.ACCEPT, filter.decide(2));
        assertEquals("Zero (even) should be ACCEPTed",
                FilterReply.ACCEPT, filter.decide(0));

        // Odd number → DENY
        assertEquals("Odd numbers should be DENYed",
                FilterReply.DENY, filter.decide(3));
        assertEquals("Negative odd number should be DENYed",
                FilterReply.DENY, filter.decide(-5));

        // Null event → NEUTRAL
        assertEquals("Null event should be NEUTRAL",
                FilterReply.NEUTRAL, filter.decide(null));
    }

    /** Verify that the filter implements {@link LifeCycle} correctly. */
    @Test
    public void testLifeCycleInterface() {
        IntegerFilter filter = new IntegerFilter();
        // The filter class implements LifeCycle, so we can treat it as such.
        LifeCycle lc = filter;

        assertFalse("Initially not started", lc.isStarted());

        lc.start();
        assertTrue("Started after start()", lc.isStarted());

        lc.stop();
        assertFalse("Stopped after stop()", lc.isStarted());
    }
}
