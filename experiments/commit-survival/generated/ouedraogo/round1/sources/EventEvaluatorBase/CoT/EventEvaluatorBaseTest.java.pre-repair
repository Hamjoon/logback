package ch.qos.logback.core.boolex;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link EventEvaluatorBase}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Public API contract (method signatures)</li>
 *   <li>Normal behaviour of getters/setters and lifecycle methods</li>
 *   <li>Edge‑case handling such as repeated {@code setName} calls, null name handling,
 *       and idempotent start/stop calls.</li>
 * </ul>
 */
public class EventEvaluatorBaseTest {

    /**
     * Minimal concrete implementation of the abstract {@link EventEvaluatorBase}
     * used solely for exercising the base‑class logic.
     */
    private static class SimpleEventEvaluator extends EventEvaluatorBase<Object> {
        @Override
        public boolean evaluate(Object event) {
            return true; // dummy implementation – not relevant for the base‑class tests
        }
    }

    /** -----------------------------------------------------------------------
     *  PUBLIC METHOD SIGNATURES (extracted from EventEvaluatorBase)
     *  -----------------------------------------------------------------------
     *  String getName()
     *  void setName(String name)                // throws IllegalStateException if name already set
     *  boolean isStarted()
     *  void start()
     *  void stop()
     */

    /** -------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS
     *  ------------------------------------------------- */

    @Test
    public void testGetNameInitiallyReturnsNull() {
        SimpleEventEvaluator evaluator = new SimpleEventEvaluator();
        assertNull("Name should be null before it is set", evaluator.getName());
    }

    @Test
    public void testSetNameAndGetName() {
        SimpleEventEvaluator evaluator = new SimpleEventEvaluator();
        String expected = "myEvaluator";
        evaluator.setName(expected);
        assertEquals("Name returned by getName() must match the value set via setName()", expected,
                evaluator.getName());
    }

    @Test
    public void testSetNameTwiceThrowsIllegalStateException() {
        SimpleEventEvaluator evaluator = new SimpleEventEvaluator();
        evaluator.setName("first");
        try {
            evaluator.setName("second");
            fail("Expected IllegalStateException when setName is called a second time");
        } catch (IllegalStateException e) {
            // expected exception – message sanity check
            assertEquals("name has been already set", e.getMessage());
        }
    }

    @Test
    public void testSetNameWithNullFirstTime() {
        SimpleEventEvaluator evaluator = new SimpleEventEvaluator();
        evaluator.setName(null); // allowed – name becomes null explicitly
        assertNull("Name should be null after setting null once", evaluator.getName());
    }

    @Test
    public void testSetNameNullSecondTimeThrows() {
        SimpleEventEvaluator evaluator = new SimpleEventEvaluator();
        evaluator.setName(null);
        try {
            evaluator.setName(null);
            fail("Expected IllegalStateException when setting null name a second time");
        } catch (IllegalStateException e) {
            // expected – same message as normal double‑set
            assertEquals("name has been already set", e.getMessage());
        }
    }

    @Test
    public void testStartSetsStartedTrue() {
        SimpleEventEvaluator evaluator = new SimpleEventEvaluator();
        assertFalse("Initially, evaluator should not be started", evaluator.isStarted());
        evaluator.start();
        assertTrue("After start(), evaluator must report started=true", evaluator.isStarted());
    }

    @Test
    public void testStopSetsStartedFalse() {
        SimpleEventEvaluator evaluator = new SimpleEventEvaluator();
        evaluator.start(); // ensure it is started first
        evaluator.stop();
        assertFalse("After stop(), evaluator must report started=false", evaluator.isStarted());
    }

    @Test
    public void testMultipleStartCallsAreIdempotent() {
        SimpleEventEvaluator evaluator = new SimpleEventEvaluator();
        evaluator.start();
        evaluator.start(); // second call should leave the state unchanged
        assertTrue("Multiple start() calls must keep started=true", evaluator.isStarted());
    }

    @Test
    public void testStopWhenNeverStarted() {
        SimpleEventEvaluator evaluator = new SimpleEventEvaluator();
        // stop without a prior start – should simply leave started as false
        evaluator.stop();
        assertFalse("stop() without prior start() must leave started=false", evaluator.isStarted());
    }

    @Test
    public void testNamePersistsAfterLifecycleChanges() {
        SimpleEventEvaluator evaluator = new SimpleEventEvaluator();
        String name = "persistentName";
        evaluator.setName(name);
        evaluator.start();
        evaluator.stop();
        assertEquals("Name must remain unchanged after start/stop cycles", name, evaluator.getName());
    }
}
