package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;

import static org.junit.Assert.*;

public class EventEvaluatorBaseTest {

    /**
     * Minimal concrete implementation of the abstract {@link EventEvaluatorBase}
     * so that we can instantiate it and exercise the non‑abstract behaviour.
     */
    private static class DummyEvaluator extends EventEvaluatorBase<String> {
        @Override
        public boolean evaluate(String event) throws EvaluationException {
            // Trivial implementation – the actual evaluation logic is irrelevant for the tests.
            return event != null && !event.isEmpty();
        }
    }

    @Test
    public void nameIsInitiallyNull() {
        DummyEvaluator eval = new DummyEvaluator();
        assertNull("Name should be null before it is set", eval.getName());
    }

    @Test
    public void setNameSucceedsOnce() {
        DummyEvaluator eval = new DummyEvaluator();

        eval.setName("myEvaluator");
        assertEquals("myEvaluator", eval.getName());

        // setting the same name again is not allowed – should throw IllegalStateException
        try {
            eval.setName("anotherName");
            fail("Expected IllegalStateException when setting name a second time");
        } catch (IllegalStateException e) {
            assertEquals("name has been already set", e.getMessage());
        }
    }

    @Test
    public void setNameAcceptsNullOnce() {
        DummyEvaluator eval = new DummyEvaluator();

        eval.setName(null);
        assertNull(eval.getName());

        try {
            eval.setName(null);
            fail("Expected IllegalStateException when setting name a second time (even if null)");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void lifecycleStartStopBehaviour() {
        DummyEvaluator eval = new DummyEvaluator();

        assertFalse("Evaluator should not be started initially", eval.isStarted());

        eval.start();
        assertTrue("Evaluator should be started after start()", eval.isStarted());

        // calling start() again must keep the state true – no exception is defined for this case
        eval.start();
        assertTrue("Evaluator should remain started after a second start()", eval.isStarted());

        eval.stop();
        assertFalse("Evaluator should be stopped after stop()", eval.isStarted());

        // stopping when already stopped is also a no‑op
        eval.stop();
        assertFalse("Evaluator should stay stopped after a second stop()", eval.isStarted());
    }

    @Test
    public void evaluateWorksIndependentlyFromBaseLogic() throws EvaluationException {
        DummyEvaluator eval = new DummyEvaluator();

        // The evaluate() implementation is trivial, we only assert that the method can be called
        // without interfering with the base class state.
        assertTrue(eval.evaluate("non‑empty"));
        assertFalse(eval.evaluate(""));
        assertFalse(eval.evaluate(null));
    }
}
