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

public class EventEvaluatorBaseTest {

    /**
     * A minimal concrete implementation of {@link EventEvaluatorBase} required for testing.
     * The {@code evaluate} method is deliberately simple – it merely checks that the
     * supplied string is non‑null and non‑empty.  This implementation is **not**
     * part of the production code; it exists solely so that we can instantiate the
     * abstract class and exercise its concrete behaviour.
     */
    private static class DummyStringEvaluator extends EventEvaluatorBase<String> {
        @Override
        public boolean evaluate(String event) throws EvaluationException {
            // Very simple rule – true for non‑null, non‑empty strings.
            return event != null && !event.isEmpty();
        }
    }

    @Test
    public void testInitialState() {
        DummyStringEvaluator evaluator = new DummyStringEvaluator();

        // By default the name is not set.
        assertNull("Name should be null before it is set", evaluator.getName());

        // The LifeCycle contract says the evaluator is not started yet.
        assertFalse("Evaluator should not be started initially", evaluator.isStarted());
    }

    @Test
    public void testSetNameOnceSucceeds() {
        DummyStringEvaluator evaluator = new DummyStringEvaluator();

        String expectedName = "myEvaluator";
        evaluator.setName(expectedName);

        assertEquals("Name returned by getName() must match the value set", expectedName, evaluator.getName());
    }

    @Test
    public void testSetNameTwiceThrows() {
        DummyStringEvaluator evaluator = new DummyStringEvaluator();
        evaluator.setName("first");

        try {
            evaluator.setName("second");
            fail("Calling setName a second time must throw IllegalStateException");
        } catch (IllegalStateException ise) {
            // Expected exception – verify the message is helpful.
            assertEquals("name has been already set", ise.getMessage());
        }
    }

    @Test
    public void testStartAndStopLifecycle() {
        DummyStringEvaluator evaluator = new DummyStringEvaluator();

        // start() should flip the started flag to true.
        evaluator.start();
        assertTrue("After start() the evaluator must report isStarted() == true", evaluator.isStarted());

        // stop() should reset the flag to false.
        evaluator.stop();
        assertFalse("After stop() the evaluator must report isStarted() == false", evaluator.isStarted());

        // Re‑starting after a stop must work again.
        evaluator.start();
        assertTrue("Evaluator should be startable again after being stopped", evaluator.isStarted());
    }

    @Test
    public void testSetNameAfterStartDoesNotAffectLifecycle() {
        DummyStringEvaluator evaluator = new DummyStringEvaluator();

        evaluator.start();
        assertTrue(evaluator.isStarted());

        // Setting the name after the evaluator has been started is allowed
        // as long as it hasn't been set before.
        evaluator.setName("lateName");
        assertEquals("lateName", evaluator.getName());

        // Lifecycle state must stay unchanged.
        assertTrue("Lifecycle state must remain started after setName()", evaluator.isStarted());
    }

    @Test
    public void testEvaluateWorksIndependentlyOfBaseMethods() throws EvaluationException {
        DummyStringEvaluator evaluator = new DummyStringEvaluator();

        // The evaluate method is not part of EventEvaluatorBase, but we verify that
        // a concrete subclass can be used without interference from the base class.
        assertTrue(evaluator.evaluate("non‑empty"));
        assertFalse(evaluator.evaluate(""));
        assertFalse(evaluator.evaluate(null));
    }
}
