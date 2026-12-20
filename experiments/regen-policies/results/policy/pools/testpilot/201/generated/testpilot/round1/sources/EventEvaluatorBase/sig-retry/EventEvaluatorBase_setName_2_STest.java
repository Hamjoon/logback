package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_setName_2_STest {

    @Test
    public void testSetNameOnceAndRejectSubsequentChanges() {
        // Create a concrete instance of the abstract EventEvaluatorBase
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Stub implementation – not relevant for this test
                return false;
            }
        };

        // Initially the name should be null
        assertNull("Name should be null before it is set", evaluator.getName());

        // Set a name for the first time and verify it is stored correctly
        String firstName = "firstEvaluator";
        evaluator.setName(firstName);
        assertEquals("Name should match the value set first", firstName, evaluator.getName());

        // Attempting to set the name a second time must fail with IllegalStateException
        String secondName = "secondEvaluator";
        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> evaluator.setName(secondName)
        );
        assertEquals("name has been already set", thrown.getMessage());

        // The name must remain unchanged after the failed attempt
        assertEquals("Name should remain unchanged after a failed second set", firstName, evaluator.getName());

        // Setting the name to null after it has already been set must also fail
        IllegalStateException nullThrown = assertThrows(
                IllegalStateException.class,
                () -> evaluator.setName(null)
        );
        assertEquals("name has been already set", nullThrown.getMessage());

        // The stored name is still the original one
        assertEquals("Name should still be the original after trying to set null", firstName, evaluator.getName());
    }
}
