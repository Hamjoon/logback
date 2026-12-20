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
 * implementation is provided for the purpose of exercising the
 * non‑abstract behaviour (name handling and life‑cycle management).
 */
public class EventEvaluatorBaseTest {

    /**
     * Minimal concrete subclass that implements the {@code evaluate}
     * contract trivially.  The implementation is not the focus of the test;
     * we only need an instantiable object.
     */
    private static class DummyEvaluator extends EventEvaluatorBase<Object> {
        @Override
        public boolean evaluate(Object event) throws NullPointerException, EvaluationException {
            // Simple deterministic implementation – always true.
            return true;
        }
    }

    @Test
    public void testInitialState() {
        DummyEvaluator evaluator = new DummyEvaluator();

        // By default the name should be null.
        assertNull("Name should be null before it is set", evaluator.getName());

        // By default the evaluator is not started.
        assertFalse("Evaluator should not be started initially", evaluator.isStarted());
    }

    @Test
    public void testSetNameOnce() {
        DummyEvaluator evaluator = new DummyEvaluator();

        // Setting a non‑null name works.
        evaluator.setName("myEvaluator");
        assertEquals("myEvaluator", evaluator.getName());

        // Setting a null name after a non‑null name should also fail
        // because the name has already been set.
        try {
            evaluator.setName(null);
            fail("Expected IllegalStateException when setting name a second time");
        } catch (IllegalStateException ise) {
            assertEquals("name has been already set", ise.getMessage());
        }
    }

    @Test
    public void testSetNameToNullFirstTime() {
        DummyEvaluator evaluator = new DummyEvaluator();

        // It is legal to set the name to null the first time.
        evaluator.setName(null);
        assertNull("Name should remain null after setting it to null", evaluator.getName());

        // Subsequent attempt to set (even to a non‑null value) must fail.
        try {
            evaluator.setName("later");
            fail("Expected IllegalStateException after name already set to null");
        } catch (IllegalStateException ise) {
            assertEquals("name has been already set", ise.getMessage());
        }
    }

    @Test
    public void testStartStopLifecycle() {
        DummyEvaluator evaluator = new DummyEvaluator();

        // start() should transition to started == true
        evaluator.start();
        assertTrue("Evaluator should be started after start()", evaluator.isStarted());

        // start() again must keep the state true (idempotent)
        evaluator.start();
        assertTrue("Evaluator should remain started after second start()", evaluator.isStarted());

        // stop() should transition to started == false
        evaluator.stop();
        assertFalse("Evaluator should not be started after stop()", evaluator.isStarted());

        // stop() again must keep the state false (idempotent)
        evaluator.stop();
        assertFalse("Evaluator should remain stopped after second stop()", evaluator.isStarted());
    }

    @Test
    public void testLifecycleMethodsFrom LifeCycleInterface() {
        // Verify that the class really implements LifeCycle and the methods behave the same.
        LifeCycle lifecycle = new DummyEvaluator();

        assertFalse(lifecycle.isStarted());
        lifecycle.start();
        assertTrue(lifecycle.isStarted());
        lifecycle.stop();
        assertFalse(lifecycle.isStarted());
    }

    @Test
    public void testContextAwareBaseBehaviourIsInherited() {
        // EventEvaluatorBase extends ContextAwareBase, so we can exercise a few
        // inherited methods to ensure they are reachable.
        DummyEvaluator evaluator = new DummyEvaluator();

        // The default context is null.
        assertNull("Context should be null before being set", evaluator.getContext());

        // Create a dummy Context (using an anonymous subclass because Context is abstract)
        Context dummyContext = new Context() {
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
            @Override public StatusManager getStatusManager() { return null; }
        };

        evaluator.setContext(dummyContext);
        assertSame("Context should be the one we set", dummyContext, evaluator.getContext());

        // Verify that addInfo does not throw (the base implementation writes to the StatusManager,
        // which is null in this test – it should be a no‑op rather than NPE).
        evaluator.addInfo("test info message");
        evaluator.addWarn("test warning");
        evaluator.addError("test error");
    }
}
