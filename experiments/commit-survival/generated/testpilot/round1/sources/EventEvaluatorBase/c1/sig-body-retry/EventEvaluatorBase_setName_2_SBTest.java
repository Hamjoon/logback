package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_setName_2_SBTest {

    @Test
    public void testSetName() {
        // Create a concrete instance of the abstract EventEvaluatorBase via an anonymous subclass
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) throws EvaluationException {
                // Simple stub implementation – always returns false
                return false;
            }
        };

        // First call to setName should succeed and store the name
        String firstName = "myEvaluator";
        evaluator.setName(firstName);
        assertEquals("Name should be stored after first setName call", firstName, evaluator.getName());

        // Second call to setName should throw IllegalStateException
        try {
            evaluator.setName("anotherName");
            fail("Expected IllegalStateException when setting name a second time");
        } catch (IllegalStateException e) {
            // Expected exception – test passes
            assertEquals("name has been already set", e.getMessage());
        }
    }
}
