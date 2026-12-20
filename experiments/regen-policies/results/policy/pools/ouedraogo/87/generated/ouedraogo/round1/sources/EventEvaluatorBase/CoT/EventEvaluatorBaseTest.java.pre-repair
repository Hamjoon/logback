package ch.qos.logback.core.boolex;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.boolex.EventEvaluatorBase;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit 4 test suite for {@link EventEvaluatorBase}.
 *
 * The test class defines a minimal concrete subclass {@code TestEventEvaluator}
 * so that the non‑abstract functionality of {@code EventEvaluatorBase} can be
 * exercised without relying on any external library code.
 *
 * All public methods of {@code EventEvaluatorBase} are covered, together with
 * identified edge‑cases such as repeated calls to {@code setName} and lifecycle
 * transitions.
 */
public class EventEvaluatorBaseTest {

    /**
     * Minimal concrete implementation of {@link EventEvaluatorBase} used only
     * for testing the base‑class behaviour.  The {@code evaluate} method simply
     * returns {@code true} for any non‑null event and throws {@link NullPointerException}
     * for {@code null} to mimic the contract of {@link EventEvaluator}.
     */
    private static class TestEventEvaluator extends EventEvaluatorBase<String> {
        @Override
        public boolean evaluate(String event) {
            if (event == null) {
                throw new NullPointerException("event is null");
            }
            return true;
        }
    }

    /**
     * Helper to create a fresh evaluator for each test.
     */
    private TestEventEvaluator createEvaluator() {
        return new TestEventEvaluator();
    }

    /* --------------------------------------------------------------
     *  Basic public‑method tests
     * -------------------------------------------------------------- */

    @Test
    public void testInitialState() {
        TestEventEvaluator evaluator = createEvaluator();

        // By default the name is null and the evaluator is not started.
        assertNull("Name should be null before it is set", evaluator.getName());
        assertFalse("Evaluator should not be started initially", evaluator.isStarted());
    }

    @Test
    public void testSetNameOnce() {
        TestEventEvaluator evaluator = createEvaluator();

        evaluator.setName("myEvaluator");
        assertEquals("Name should be set correctly", "myEvaluator", evaluator.getName());

        // Second call must fail with IllegalStateException
        try {
            evaluator.setName("anotherName");
            fail("Second call to setName should throw IllegalStateException");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void testSetNameWithNullAllowed() {
        TestEventEvaluator evaluator = createEvaluator();

        // First call with null is allowed because the field is still null
        evaluator.setName(null);
        assertNull("Name should be null after setting null", evaluator.getName());

        // After a null assignment the field is still null, therefore a second
        // call is also permitted.
        evaluator.setName("realName");
        assertEquals("Name should be updated to the new non‑null value", "realName", evaluator.getName());
    }

    @Test
    public void testLifecycleStartStop() {
        TestEventEvaluator evaluator = createEvaluator();

        // start → started must become true
        evaluator.start();
        assertTrue("Evaluator should be started after start()", evaluator.isStarted());

        // stop → started must become false
        evaluator.stop();
        assertFalse("Evaluator should not be started after stop()", evaluator.isStarted());
    }

    @Test
    public void testStopWhenNotStarted() {
        TestEventEvaluator evaluator = createEvaluator();

        // stop without a prior start should simply keep the state false
        evaluator.stop();
        assertFalse("Evaluator should remain not started after stop() when it was never started", evaluator.isStarted());
    }

    @Test
    public void testEvaluateNonNullEvent() throws EvaluationException {
        TestEventEvaluator evaluator = createEvaluator();

        // The concrete subclass returns true for any non‑null event
        assertTrue("evaluate should return true for a non‑null event", evaluator.evaluate("some event"));
    }

    @Test(expected = NullPointerException.class)
    public void testEvaluateNullEventThrowsException() throws EvaluationException {
        TestEventEvaluator evaluator = createEvaluator();

        // According to the contract, a null argument must result in NPE
        evaluator.evaluate(null);
    }

    /* --------------------------------------------------------------
     *  Edge‑case / exception handling tests
     * -------------------------------------------------------------- */

    @Test
    public void testRepeatedSetNameAfterNullDoesNotThrow() {
        TestEventEvaluator evaluator = createEvaluator();

        // First set to null – allowed
        evaluator.setName(null);
        // Second set to another null – also allowed
        evaluator.setName(null);
        // Third set to a real name – allowed because the field is still null
        evaluator.setName("finalName");
        assertEquals("finalName", evaluator.getName());
    }

    @Test
    public void testStartIdempotent() {
        TestEventEvaluator evaluator = createEvaluator();

        evaluator.start();
        assertTrue(evaluator.isStarted());

        // calling start again must keep the state true and must not throw
        evaluator.start();
        assertTrue("Calling start() repeatedly should keep evaluator started", evaluator.isStarted());
    }

    @Test
    public void testStopIdempotent() {
        TestEventEvaluator evaluator = createEvaluator();

        // Ensure stop can be called multiple times safely
        evaluator.stop();
        assertFalse(evaluator.isStarted());

        evaluator.stop();
        assertFalse("Calling stop() repeatedly should keep evaluator not started", evaluator.isStarted());
    }
}
