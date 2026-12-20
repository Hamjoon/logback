package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link EventEvaluatorBase}.
 *
 * The tests focus on the concrete behaviour provided by the abstract base class:
 * <ul>
 *   <li>name handling (getter, setter and illegal‑state protection)</li>
 *   <li>life‑cycle methods {@code start()}, {@code stop()} and {@code isStarted()}</li>
 * </ul>
 *
 * A minimal concrete subclass is defined locally so that the abstract class can be instantiated.
 */
public class EventEvaluatorBaseTest {

    /**
     * Minimal concrete implementation of {@link EventEvaluatorBase}.
     * The {@code evaluate} method is not exercised by these tests, but it is required
     * to make the class instantiable.
     */
    private static class DummyEvaluator extends EventEvaluatorBase<String> {
        @Override
        public boolean evaluate(String event) {
            // Simple implementation – not relevant for the tests in this class.
            return event != null && !event.isEmpty();
        }
    }

    /** Helper to create a fresh instance for each test. */
    private DummyEvaluator newEvaluator() {
        return new DummyEvaluator();
    }

    @Test
    public void testInitialState() {
        DummyEvaluator ev = newEvaluator();

        // By default the name is not set and the evaluator is not started.
        assertNull("Initial name should be null", ev.getName());
        assertFalse("Evaluator should not be started initially", ev.isStarted());
    }

    @Test
    public void testSetNameOnce() {
        DummyEvaluator ev = newEvaluator();

        ev.setName("myEvaluator");
        assertEquals("Name should be stored after first set", "myEvaluator", ev.getName());
    }

    @Test
    public void testSetNameTwiceThrowsIllegalStateException() {
        DummyEvaluator ev = newEvaluator();

        ev.setName("first");
        try {
            ev.setName("second");
            fail("Second call to setName should throw IllegalStateException");
        } catch (IllegalStateException e) {
            // expected exception
            assertEquals("Exception message should be as defined in the class",
                    "name has been already set", e.getMessage());
        }
    }

    @Test
    public void testSetNameWithNullAllowedMultipleTimes() {
        DummyEvaluator ev = newEvaluator();

        // First set with null – allowed because the internal field is still null.
        ev.setName(null);
        assertNull("Name should remain null after setting null", ev.getName());

        // Second set with null – also allowed because the field is still null.
        ev.setName(null);
        assertNull("Name should still be null after second null set", ev.getName());
    }

    @Test
    public void testStartStopLifecycle() {
        DummyEvaluator ev = newEvaluator();

        // Initially not started.
        assertFalse(ev.isStarted());

        // Start once – should become true.
        ev.start();
        assertTrue("Evaluator should be started after start()", ev.isStarted());

        // Starting again must keep the state true (idempotent).
        ev.start();
        assertTrue("Evaluator should remain started after second start()", ev.isStarted());

        // Stop – should become false.
        ev.stop();
        assertFalse("Evaluator should be stopped after stop()", ev.isStarted());

        // Stopping again must keep the state false (idempotent).
        ev.stop();
        assertFalse("Evaluator should remain stopped after second stop()", ev.isStarted());
    }

    @Test
    public void testLifecycleMethodsDoNotAffectName() {
        DummyEvaluator ev = newEvaluator();
        ev.setName("lifecycleTest");

        ev.start();
        assertEquals("Name must stay unchanged after start()", "lifecycleTest", ev.getName());

        ev.stop();
        assertEquals("Name must stay unchanged after stop()", "lifecycleTest", ev.getName());
    }
}
