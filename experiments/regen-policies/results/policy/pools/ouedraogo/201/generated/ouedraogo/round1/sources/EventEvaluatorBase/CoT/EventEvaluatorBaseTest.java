package ch.qos.logback.core.boolex;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link EventEvaluatorBase}.
 *
 * The class under test is abstract, therefore a minimal concrete
 * implementation is provided inside the test suite solely to exercise
 * the non‑abstract behaviour defined in {@link EventEvaluatorBase}.
 */
public class EventEvaluatorBaseTest {

    /**
     * Minimal concrete subclass used only for testing the base class
     * functionality. The {@code evaluate} method simply returns {@code true}
     * for any non‑null event and throws {@link NullPointerException} for a
     * {@code null} event, mirroring the contract of {@link EventEvaluator}.
     */
    private static class DummyEvaluator extends EventEvaluatorBase<Object> {
        @Override
        public boolean evaluate(Object event) {
            if (event == null) {
                throw new NullPointerException("event is null");
            }
            return true;
        }
    }

    /** Helper to create a fresh instance for each test. */
    private EventEvaluatorBase<Object> newEvaluator() {
        return new DummyEvaluator();
    }

    // -----------------------------------------------------------------
    // Basic behaviour tests
    // -----------------------------------------------------------------

    @Test
    public void testInitialState() {
        EventEvaluatorBase<Object> ev = newEvaluator();
        assertNull("Name should be null before it is set", ev.getName());
        assertFalse("Evaluator should not be started initially", ev.isStarted());
    }

    @Test
    public void testSetNameOnce() {
        EventEvaluatorBase<Object> ev = newEvaluator();
        ev.setName("myEvaluator");
        assertEquals("myEvaluator", ev.getName());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetNameTwiceThrows() {
        EventEvaluatorBase<Object> ev = newEvaluator();
        ev.setName("first");
        // second call must fail
        ev.setName("second");
    }

    @Test
    public void testSetNameWithNullAllowsSubsequentSet() {
        EventEvaluatorBase<Object> ev = newEvaluator();

        // First call with null – allowed because internal name is still null
        ev.setName(null);
        assertNull(ev.getName());

        // Second call with a real name – also allowed because the field is still null
        ev.setName("later");
        assertEquals("later", ev.getName());
    }

    @Test
    public void testStartAndStopLifecycle() {
        EventEvaluatorBase<Object> ev = newEvaluator();

        ev.start();
        assertTrue("Evaluator should be started after start()", ev.isStarted());

        ev.stop();
        assertFalse("Evaluator should not be started after stop()", ev.isStarted());
    }

    @Test
    public void testRepeatedStartAndStop() {
        EventEvaluatorBase<Object> ev = newEvaluator();

        // Multiple starts – should stay started
        ev.start();
        ev.start();
        assertTrue(ev.isStarted());

        // Multiple stops – should stay stopped
        ev.stop();
        ev.stop();
        assertFalse(ev.isStarted());
    }

    // -----------------------------------------------------------------
    // Edge‑case / exception handling tests
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testEvaluateNullEventThrows() {
        EventEvaluatorBase<Object> ev = newEvaluator();
        ev.evaluate(null);
    }

    @Test
    public void testEvaluateNonNullEventReturnsTrue() {
        EventEvaluatorBase<Object> ev = newEvaluator();
        assertTrue(ev.evaluate(new Object()));
    }
}
