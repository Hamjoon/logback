package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_getName_1_STest {

    @Test
    public void testGetName() {
        // EventEvaluatorBase is abstract, so we create an anonymous concrete subclass.
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation; the actual logic is irrelevant for this test.
                return false;
            }
        };

        String expectedName = "myEvaluator";
        evaluator.setName(expectedName);

        String actualName = evaluator.getName();

        assertEquals("The name returned by getName() should match the name set via setName()", 
                     expectedName, actualName);
    }
}
