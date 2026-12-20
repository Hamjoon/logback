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
                // Simple stub implementation – not relevant for this test
                return false;
            }
        };

        String expectedName = "myEvaluator";
        evaluator.setName(expectedName);

        // Verify that the name was correctly stored
        assertEquals("The name set via setName should be returned by getName", 
                     expectedName, evaluator.getName());
    }
}
