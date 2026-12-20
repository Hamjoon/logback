package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBaseTest {

    /**
     * Minimal concrete implementation of the abstract {@link EventEvaluatorBase}
     * so that we can instantiate it and test the concrete behaviour defined in the
     * base class.
     */
    private static class DummyEvaluator extends EventEvaluatorBase<Object> {
        @Override
        public boolean evaluate(Object event) {
            // The actual evaluation logic is irrelevant for the tests that target
            // the lifecycle and naming behaviour of the base class.
            return true;
        }
    }

    @Test
    public void testInitialState() {
        DummyEvaluator eval = new DummyEvaluator();

        // By default no name has been set and the evaluator is not started.
        assertNull("Name should be null before it is set", eval.getName());
        assertFalse("Evaluator should not be started initially", eval.isStarted());
    }

    @Test
    public void testSetNameOnce() {
        DummyEvaluator eval = new DummyEvaluator();

        eval.setName("myEvaluator");
        assertEquals("Name should be stored correctly", "myEvaluator", eval.getName());

        // Setting a second (different) name must fail – the first successful set
        // locks the name for the lifetime of the instance.
        try {
            eval.setName("anotherName");
            fail("Second call to setName should throw IllegalStateException");
        } catch (IllegalStateException e) {
            // Expected exception – message is part of the contract.
            assertEquals("name has been already set", e.getMessage());
        }
    }

    @Test
    public void testSetNameToNullIsAllowedOnlyOnce() {
        DummyEvaluator eval = new DummyEvaluator();

        // Null is a legal value – the contract only forbids re‑assigning.
        eval.setName(null);
        assertNull("Name should be null after setting null", eval.getName());

        // Second attempt, even with null again, must still throw.
        try {
            eval.setName(null);
            fail("Second call to setName(null) should throw IllegalStateException");
        } catch (IllegalStateException e) {
            // Expected
        }
    }

    @Test
    public void testStartChangesStartedFlag() {
        DummyEvaluator eval = new DummyEvaluator();

        eval.start();
        assertTrue("start() must set started flag to true", eval.isStarted());

        // Starting again should keep the flag true and not throw.
        eval.start();
        assertTrue("Repeated start() should leave started flag true", eval.isStarted());
    }

    @Test
    public void testStopChangesStartedFlag() {
        DummyEvaluator eval = new DummyEvaluator();

        // Stop without a prior start must simply set the flag to false.
        eval.stop();
        assertFalse("stop() on a never‑started evaluator must leave started false", eval.isStarted());

        // Start then stop – normal lifecycle.
        eval.start();
        assertTrue(eval.isStarted());

        eval.stop();
        assertFalse("stop() must reset started flag to false", eval.isStarted());

        // Re‑stopping must stay false and not throw.
        eval.stop();
        assertFalse("Repeated stop() should keep started flag false", eval.isStarted());
    }

    @Test
    public void testStartStopSequenceMultipleTimes() {
        DummyEvaluator eval = new DummyEvaluator();

        for (int i = 0; i < 5; i++) {
            eval.start();
            assertTrue("Iteration " + i + ": should be started after start()", eval.isStarted());

            eval.stop();
            assertFalse("Iteration " + i + ": should be stopped after stop()", eval.isStarted());
        }
    }
}
