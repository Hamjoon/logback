package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_getName_1_SBTest {

    // Minimal concrete implementation of the abstract EventEvaluatorBase
    private static class DummyEvaluator extends EventEvaluatorBase<Object> {
        @Override
        public boolean evaluate(Object event) {
            // No real evaluation needed for this test
            return false;
        }
    }

    @Test
    public void testGetName() {
        DummyEvaluator evaluator = new DummyEvaluator();
        String expectedName = "myEvaluator";

        // Set the name using the public setter
        evaluator.setName(expectedName);

        // Verify that getName returns the name that was set
        assertEquals(expectedName, evaluator.getName());
    }
}
