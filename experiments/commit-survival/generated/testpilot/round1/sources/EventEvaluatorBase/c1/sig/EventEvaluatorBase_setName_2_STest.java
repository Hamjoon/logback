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
                // Simple stub implementation; the actual evaluation logic is irrelevant for this test
                return false;
            }
        };

        // Initially the name should be null
        assertNull("Name should be null before being set", evaluator.getName());

        // Set a non‑null name and verify it is stored correctly
        String firstName = "myEvaluator";
        evaluator.setName(firstName);
        assertEquals("Name should match the value set", firstName, evaluator.getName());

        // Set the name to null again and verify the change
        evaluator.setName(null);
        assertNull("Name should be null after being set to null", evaluator.getName());
    }
}
