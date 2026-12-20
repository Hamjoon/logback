package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_setName_2_STest {

    // Minimal concrete implementation of the abstract EventEvaluatorBase
    private static class DummyEvaluator extends EventEvaluatorBase<Object> {
        @Override
        public boolean evaluate(Object event) {
            // No real evaluation needed for the name‑related test
            return false;
        }
    }

    @Test
    public void testSetNameOnce() {
        DummyEvaluator evaluator = new DummyEvaluator();

        // Initially the name should be null
        assertNull("Name should be null before it is set", evaluator.getName());

        // Set a non‑null name and verify it is stored correctly
        String firstName = "myEvaluator";
        evaluator.setName(firstName);
        assertEquals("Name should match the value set", firstName, evaluator.getName());
    }

    @Test
    public void testSetNameSecondTimeThrows() {
        DummyEvaluator evaluator = new DummyEvaluator();

        // First set works
        evaluator.setName("first");

        // Second set must fail with IllegalStateException
        try {
            evaluator.setName("second");
            fail("Expected IllegalStateException when setting name a second time");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void testSetNameToNullAfterSetThrows() {
        DummyEvaluator evaluator = new DummyEvaluator();

        // First set works
        evaluator.setName("someName");

        // Setting to null after a name has been set must also fail
        try {
            evaluator.setName(null);
            fail("Expected IllegalStateException when setting name to null after it has been set");
        } catch (IllegalStateException e) {
            // expected
        }
    }
}
