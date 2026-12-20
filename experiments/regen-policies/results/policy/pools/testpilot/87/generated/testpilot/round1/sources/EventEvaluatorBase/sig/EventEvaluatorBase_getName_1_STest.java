package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EventEvaluatorBase_getName_1_STest {

    @Test
    public void testGetName() {
        // Create a concrete instance of the abstract EventEvaluatorBase
        EventEvaluatorBase<String> evaluator = new EventEvaluatorBase<String>() {
            @Override
            public boolean evaluate(String event) {
                // Simple stub implementation – not relevant for the name test
                return false;
            }
        };

        // Initially the name should be null
        assertNull("Name should be null before it is set", evaluator.getName());

        // Set a name and verify that getName returns the same value
        String expectedName = "myTestEvaluator";
        evaluator.setName(expectedName);

        // Classic JUnit assertion
        assertEquals("getName should return the name that was set", expectedName, evaluator.getName());

        // Hamcrest assertion for the same check
        assertThat("Hamcrest matcher should confirm the name", evaluator.getName(), Matchers.is(expectedName));
    }
}
