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
 * Comprehensive JUnit‑4 test suite for {@link EventEvaluatorBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default state after construction.</li>
 *   <li>Normal usage of {@code getName}, {@code setName}, {@code isStarted},
 *       {@code start} and {@code stop}.</li>
 *   <li>Edge‑cases such as setting the name twice, setting a {@code null}
 *       name, and idempotent start/stop calls.</li>
 *   <li>Exception handling – verifying that an {@link IllegalStateException}
 *       is thrown when attempting to set the name a second time.</li>
 * </ul>
 *
 * A minimal concrete subclass {@code DummyEventEvaluator} is defined inside the
 * test class because {@code EventEvaluatorBase} is abstract. The subclass
 * provides a trivial implementation of {@code evaluate} so that the abstract
 * class can be instantiated without using any external mocking framework.
 */
public class EventEvaluatorBaseTest {

    /**
     * Minimal concrete implementation of {@link EventEvaluatorBase}.
     * The generic type is {@code Object} because the evaluation logic is
     * irrelevant for the tests that focus on the base‑class behaviour.
     */
    private static class DummyEventEvaluator extends EventEvaluatorBase<Object> {
        @Override
        public boolean evaluate(Object event) throws EvaluationException {
            // Simple deterministic implementation – not used in the tests.
            return true;
        }
    }

    /** Helper to create a fresh instance for each test. */
    private DummyEventEvaluator newEvaluator() {
        return new DummyEventEvaluator();
    }

    // -----------------------------------------------------------------------
    //  Tests for the default state of a newly created evaluator
    // -----------------------------------------------------------------------

    @Test
    public void defaultNameIsNull() {
        EventEvaluatorBase<Object> ev = newEvaluator();
        assertNull("Name should be null before it is set", ev.getName());
    }

    @Test
    public void defaultStartedIsFalse() {
        EventEvaluatorBase<Object> ev = newEvaluator();
        assertFalse("Evaluator should not be started initially", ev.isStarted());
    }

    // -----------------------------------------------------------------------
    //  Tests for setName / getName
    // -----------------------------------------------------------------------

    @Test
    public void setNameAssignsName() {
        EventEvaluatorBase<Object> ev = newEvaluator();
        ev.setName("myEvaluator");
        assertEquals("Name should be the one that was set", "myEvaluator", ev.getName());
    }

    @Test
    public void setNameAllowsNullWhenNotPreviouslySet() {
        EventEvaluatorBase<Object> ev = newEvaluator();
        ev.setName(null);                     // legal – name was not set before
        assertNull("Name should be null after setting null", ev.getName());
    }

    @Test(expected = IllegalStateException.class)
    public void setNameTwiceThrowsIllegalStateException() {
        EventEvaluatorBase<Object> ev = newEvaluator();
        ev.setName("first");
        // Second call must fail
        ev.setName("second");
    }

    // -----------------------------------------------------------------------
    //  Tests for start / stop / isStarted
    // -----------------------------------------------------------------------

    @Test
    public void startChangesStartedToTrue() {
        EventEvaluatorBase<Object> ev = newEvaluator();
        ev.start();
        assertTrue("After start() evaluator should be started", ev.isStarted());
    }

    @Test
    public void stopChangesStartedToFalse() {
        EventEvaluatorBase<Object> ev = newEvaluator();
        ev.start();               // ensure it is started first
        ev.stop();
        assertFalse("After stop() evaluator should not be started", ev.isStarted());
    }

    @Test
    public void stopWhenNeverStartedLeavesStartedFalse() {
        EventEvaluatorBase<Object> ev = newEvaluator();
        ev.stop();                 // no prior start()
        assertFalse("stop() without prior start() must leave started as false", ev.isStarted());
    }

    @Test
    public void startIsIdempotent() {
        EventEvaluatorBase<Object> ev = newEvaluator();
        ev.start();
        ev.start();                // second start should keep it true, no exception
        assertTrue("Multiple start() calls must keep started true", ev.isStarted());
    }

    @Test
    public void stopIsIdempotent() {
        EventEvaluatorBase<Object> ev = newEvaluator();
        ev.stop();                 // first stop – already false
        ev.stop();                 // second stop – still false, no exception
        assertFalse("Multiple stop() calls must keep started false", ev.isStarted());
    }

    // -----------------------------------------------------------------------
    //  Additional sanity test – ensure that the concrete subclass works
    // -----------------------------------------------------------------------

    @Test
    public void evaluateReturnsTrueForConcreteSubclass() throws EvaluationException {
        DummyEventEvaluator ev = newEvaluator();
        assertTrue("Dummy evaluator should always return true", ev.evaluate(new Object()));
    }
}
