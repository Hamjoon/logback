package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_setName_2_SBTest {

    @Test
    public void testSetName() {
        // Create a concrete instance of the abstract EventEvaluatorBase via an anonymous subclass
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation for testing purposes
                return false;
            }
        };

        // First call to setName should succeed and store the name
        String firstName = "firstName";
        evaluator.setName(firstName);
        assertEquals("The name should be stored after the first setName call", firstName, evaluator.getName());

        // Second call to setName must throw IllegalStateException
        try {
            evaluator.setName("secondName");
            fail("Expected IllegalStateException when setting name a second time");
        } catch (IllegalStateException e) {
            assertEquals("Exception message should match", "name has been already set", e.getMessage());
        }
    }
}
