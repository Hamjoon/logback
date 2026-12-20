package ch.qos.logback.core.boolex;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link EventEvaluatorBase}.
 *
 * <p>This test class covers:
 * <ul>
 *   <li>normal use of the public API (getName, setName, start, stop, isStarted)</li>
 *   <li>edge‑case and exception handling (setting the name twice, null name)</li>
 * </ul>
 *
 * <p>A minimal concrete subclass {@code DummyEvaluator} is defined inside the test
 * because {@code EventEvaluatorBase} is abstract.  The subclass implements the
 * {@link EventEvaluator#evaluate(Object)} method with a trivial implementation
 * (always returns {@code true}) – the method itself is not the focus of these tests.
 */
public class EventEvaluatorBaseTest {

    /**
     * Minimal concrete implementation of {@link EventEvaluatorBase}.  It provides
     * a deterministic {@code evaluate} method so that the class can be instantiated.
     */
    private static class DummyEvaluator extends EventEvaluatorBase<String> {
        @Override
        public boolean evaluate(String event) throws NullPointerException, EvaluationException {
            // Simple implementation – not relevant for the tests of the base class.
            if (event == null) {
                throw new NullPointerException("event is null");
            }
            return true;
        }
    }

    /** Helper to create a fresh evaluator for each test. */
    private DummyEvaluator newEvaluator() {
        return new DummyEvaluator();
    }

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testGetAndSetName_NormalFlow() {
        DummyEvaluator ev = newEvaluator();

        // initially name is null
        assertNull("Name should be null before it is set", ev.getName());

        // set a name and verify it is stored
        String expectedName = "myEvaluator";
        ev.setName(expectedName);
        assertEquals("Name should match the one that was set", expectedName, ev.getName());
    }

    @Test
    public void testStartAndIsStarted() {
        DummyEvaluator ev = newEvaluator();

        // initially not started
        assertFalse("Evaluator should not be started initially", ev.isStarted());

        // after start() it must be started
        ev.start();
        assertTrue("Evaluator should be started after start()", ev.isStarted());
    }

    @Test
    public void testStopAndIsStarted() {
        DummyEvaluator ev = newEvaluator();

        // start first so we can stop later
        ev.start();
        assertTrue("Evaluator should be started after start()", ev.isStarted());

        // stop and verify the flag is cleared
        ev.stop();
        assertFalse("Evaluator should not be started after stop()", ev.isStarted());
    }

    /* -------------------------------------------------
     *  Edge‑case / exception handling tests
     * ------------------------------------------------- */

    @Test
    public void testSetName_AlreadySet_ThrowsIllegalStateException() {
        DummyEvaluator ev = newEvaluator();

        ev.setName("first");
        try {
            ev.setName("second");
            fail("Setting name a second time must throw IllegalStateException");
        } catch (IllegalStateException ise) {
            // expected – verify message for completeness
            assertEquals("name has been already set", ise.getMessage());
        }
    }

    @Test
    public void testSetName_NullAllowed() {
        // The implementation does not forbid null – it only checks if a name was already set.
        DummyEvaluator ev = newEvaluator();

        ev.setName(null);
        assertNull("Name should be null after explicitly setting it to null", ev.getName());

        // setting again (even to a non‑null) must still fail because a name (null) is already stored
        try {
            ev.setName("later");
            fail("Second call to setName (even after a null first call) must throw IllegalStateException");
        } catch (IllegalStateException ise) {
            // expected
        }
    }

    @Test
    public void testStartMultipleTimes_Idempotent() {
        DummyEvaluator ev = newEvaluator();

        ev.start();
        assertTrue(ev.isStarted());

        // second start should leave the state unchanged and must not throw
        ev.start();
        assertTrue("Evaluator should stay started after a second start()", ev.isStarted());
    }

    @Test
    public void testStopMultipleTimes_Idempotent() {
        DummyEvaluator ev = newEvaluator();

        // stop without a prior start – should simply keep started == false
        ev.stop();
        assertFalse(ev.isStarted());

        // start then stop twice
        ev.start();
        ev.stop();
        assertFalse(ev.isStarted());

        ev.stop(); // second stop – still false, no exception
        assertFalse(ev.isStarted());
    }

    /* -------------------------------------------------
     *  Integration sanity check – evaluate method works
     * ------------------------------------------------- */

    @Test
    public void testEvaluate_NonNullEvent_ReturnsTrue() throws Exception {
        DummyEvaluator ev = newEvaluator();
        assertTrue("evaluate should return true for any non‑null string", ev.evaluate("any"));
    }

    @Test(expected = NullPointerException.class)
    public void testEvaluate_NullEvent_ThrowsNullPointerException() throws Exception {
        DummyEvaluator ev = newEvaluator();
        ev.evaluate(null); // should propagate NullPointerException from DummyEvaluator
    }
}
