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
 * Unit tests for {@link EventEvaluatorBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic behaviour of getters/setters and lifecycle methods.</li>
 *   <li>Edge‑case handling such as setting the name twice.</li>
 *   <li>Idempotent start/stop calls.</li>
 *   <li>Behaviour when {@code null} is supplied as a name.</li>
 * </ul>
 *
 * A minimal concrete subclass of {@code EventEvaluatorBase} is provided
 * because the class under test is abstract.
 */
public class EventEvaluatorBaseTest {

    /**
     * Minimal concrete implementation required for instantiating the abstract class.
     */
    private static class DummyEvaluator extends EventEvaluatorBase<String> {
        @Override
        public boolean evaluate(String event) throws NullPointerException, EvaluationException {
            // Simple deterministic implementation – never used in the current tests.
            return event != null && !event.isEmpty();
        }
    }

    /**
     * Helper to obtain a fresh instance for each test.
     */
    private EventEvaluatorBase<String> newEvaluator() {
        return new DummyEvaluator();
    }

    // -----------------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testGetNameInitiallyNull() {
        EventEvaluatorBase<String> ev = newEvaluator();
        assertNull("Name should be null before it is set", ev.getName());
    }

    @Test
    public void testSetNameAndGetName() {
        EventEvaluatorBase<String> ev = newEvaluator();
        ev.setName("myEvaluator");
        assertEquals("myEvaluator", ev.getName());
    }

    @Test
    public void testIsStartedInitiallyFalse() {
        EventEvaluatorBase<String> ev = newEvaluator();
        assertFalse("Evaluator should not be started initially", ev.isStarted());
    }

    @Test
    public void testStartChangesStateToStarted() {
        EventEvaluatorBase<String> ev = newEvaluator();
        ev.start();
        assertTrue("Evaluator should be started after start()", ev.isStarted());
    }

    @Test
    public void testStopChangesStateToStopped() {
        EventEvaluatorBase<String> ev = newEvaluator();
        ev.start(); // put it into started state first
        ev.stop();
        assertFalse("Evaluator should be stopped after stop()", ev.isStarted());
    }

    // -----------------------------------------------------------------------
    //  Edge‑case & exception handling tests
    // -----------------------------------------------------------------------

    @Test(expected = IllegalStateException.class)
    public void testSetNameTwiceThrowsException() {
        EventEvaluatorBase<String> ev = newEvaluator();
        ev.setName("first");
        // Second call must fail
        ev.setName("second");
    }

    @Test
    public void testSetNameWithNullWhenNameNotYetSet() {
        EventEvaluatorBase<String> ev = newEvaluator();
        ev.setName(null); // allowed – no IllegalStateException because name was null
        assertNull("Name should be null after setting null explicitly", ev.getName());
    }

    @Test
    public void testSetNameWithNullAfterNonNullNameThrows() {
        EventEvaluatorBase<String> ev = newEvaluator();
        ev.setName("nonNull");
        try {
            ev.setName(null);
            fail("Expected IllegalStateException when setting name a second time, even with null");
        } catch (IllegalStateException expected) {
            // expected path
        }
    }

    @Test
    public void testStartIsIdempotent() {
        EventEvaluatorBase<String> ev = newEvaluator();
        ev.start();
        assertTrue(ev.isStarted());
        ev.start(); // second call should keep it started
        assertTrue("Repeated start() should keep evaluator started", ev.isStarted());
    }

    @Test
    public void testStopIsIdempotent() {
        EventEvaluatorBase<String> ev = newEvaluator();
        ev.stop(); // stopping when not started should stay false
        assertFalse(ev.isStarted());
        ev.start();
        ev.stop();
        assertFalse(ev.isStarted());
        ev.stop(); // second stop should keep it stopped
        assertFalse("Repeated stop() should keep evaluator stopped", ev.isStarted());
    }

    @Test
    public void testLifecycleDoesNotAffectName() {
        EventEvaluatorBase<String> ev = newEvaluator();
        ev.setName("persistent");
        ev.start();
        ev.stop();
        assertEquals("Name must survive lifecycle calls", "persistent", ev.getName());
    }
}
