package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_setName_2_STest {

    @Test
    public void testSetName() {
        // Create a concrete instance of the abstract EventEvaluatorBase
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation; the actual logic is irrelevant for this test
                return false;
            }
        };

        // Initially the name should be null
        assertNull("Name should be null before it is set", evaluator.getName());

        // Set a name and verify it is stored correctly
        String firstName = "firstEvaluator";
        evaluator.setName(firstName);
        assertEquals("Name should match the value set first", firstName, evaluator.getName());

        // Change the name and verify the new value is stored
        String secondName = "secondEvaluator";
        evaluator.setName(secondName);
        assertEquals("Name should be updated to the new value", secondName, evaluator.getName());

        // Setting the name to null should clear it
        evaluator.setName(null);
        assertNull("Name should be null after being set to null", evaluator.getName());
    }
}
