package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_getName_1_SBTest {

    // Simple concrete subclass of EventEvaluatorBase for testing purposes.
    private static class DummyEvaluator extends EventEvaluatorBase<Object> {
        @Override
        public boolean evaluate(Object event) {
            // No real evaluation needed for this test.
            return false;
        }
    }

    @Test
    public void testGetName() {
        // Create an instance of the concrete subclass.
        DummyEvaluator evaluator = new DummyEvaluator();

        // Initially the name should be null.
        assertNull("Name should be null before it is set", evaluator.getName());

        // Set a name and verify that getName returns the same value.
        String expectedName = "myTestEvaluator";
        evaluator.setName(expectedName);
        assertEquals("getName should return the name that was set", expectedName, evaluator.getName());
    }
}
