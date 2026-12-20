package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_setName_2_SBTest {

    @Test
    public void testSetName() {
        // Create a concrete instance of the abstract EventEvaluatorBase via an anonymous subclass
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // trivial implementation for testing purposes
                return true;
            }
        };

        // First call to setName should succeed
        String firstName = "myEvaluator";
        evaluator.setName(firstName);
        assertEquals("The name should be stored after the first setName call", firstName, evaluator.getName());

        // Second call to setName must throw IllegalStateException
        try {
            evaluator.setName("anotherName");
            fail("Expected IllegalStateException when setting name a second time");
        } catch (IllegalStateException ise) {
            // expected exception – optionally verify the message
            assertEquals("name has been already set", ise.getMessage());
        }
    }
}
