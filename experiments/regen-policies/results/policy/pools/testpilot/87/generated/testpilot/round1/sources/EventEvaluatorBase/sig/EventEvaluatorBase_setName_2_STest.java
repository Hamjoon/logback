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
    public void testSetName() {
        DummyEvaluator evaluator = new DummyEvaluator();

        // Initially the name should be null
        assertNull("Name should be null before it is set", evaluator.getName());

        // Set a non‑null name and verify it is stored correctly
        String firstName = "myEvaluator";
        evaluator.setName(firstName);
        assertEquals("Name should match the value set", firstName, evaluator.getName());

        // Change the name to another value
        String secondName = "anotherName";
        evaluator.setName(secondName);
        assertEquals("Name should be updated to the new value", secondName, evaluator.getName());

        // Setting the name to null should clear it
        evaluator.setName(null);
        assertNull("Name should be null after setting it to null", evaluator.getName());
    }
}
