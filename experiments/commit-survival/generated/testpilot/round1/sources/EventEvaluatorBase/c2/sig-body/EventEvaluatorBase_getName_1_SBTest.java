package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_getName_1_SBTest {

    // Minimal concrete subclass required to instantiate the abstract EventEvaluatorBase
    private static class DummyEvaluator extends EventEvaluatorBase<Object> {
        @Override
        public boolean evaluate(Object event) {
            // Simple stub implementation; the actual logic is irrelevant for this test
            return false;
        }
    }

    @Test
    public void testGetName() {
        DummyEvaluator evaluator = new DummyEvaluator();

        // By default the name should be null
        assertNull("Name should be null before it is set", evaluator.getName());

        // Set a name and verify that getName returns the same value
        String expectedName = "myTestEvaluator";
        evaluator.setName(expectedName);
        assertEquals("getName should return the name that was set", expectedName, evaluator.getName());
    }
}
