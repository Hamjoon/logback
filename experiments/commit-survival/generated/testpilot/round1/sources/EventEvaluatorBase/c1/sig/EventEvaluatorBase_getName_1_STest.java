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
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation – not relevant for the name test
                return false;
            }
        };

        // By default the name should be null
        assertNull("Name should be null before it is set", evaluator.getName());

        // Set a name and verify that getName returns the same value
        String expectedName = "myTestEvaluator";
        evaluator.setName(expectedName);

        // Classic JUnit assertion
        assertEquals("getName should return the name that was set", expectedName, evaluator.getName());

        // Hamcrest assertion for additional confidence
        assertThat("Hamcrest check for name equality", evaluator.getName(), Matchers.is(expectedName));
    }
}
