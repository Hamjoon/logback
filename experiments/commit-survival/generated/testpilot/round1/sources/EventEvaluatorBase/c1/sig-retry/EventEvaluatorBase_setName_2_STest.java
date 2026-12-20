package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_setName_2_STest {

    @Test
    public void testSetNameOnce() {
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
    }

    @Test
    public void testSetNameTwiceThrows() {
        // Create a concrete instance of the abstract EventEvaluatorBase
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation; the actual evaluation logic is irrelevant for this test
                return false;
            }
        };

        // First set succeeds
        evaluator.setName("first");

        // Second set must fail with IllegalStateException
        try {
            evaluator.setName("second");
            fail("Expected IllegalStateException when setting name a second time");
        } catch (IllegalStateException e) {
            // expected exception
        }
    }
}
