package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Fixed test for {@link JaninoEventEvaluatorBase#evaluate(Object)}.
 *
 * The original test failed because {@link JaninoEventEvaluatorBase} is abstract and
 * requires an implementation of {@code getParameterValues(T)}.  The anonymous
 * subclass now provides a concrete implementation that returns an empty map,
 * which is sufficient for the expression used in the test.
 */
public class JaninoEventEvaluatorBase_evaluate_2_STest {

    // Simple event class used for the test
    public static class SimpleEvent {
        private final String message;

        public SimpleEvent(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    @Test
    public void testEvaluate() throws Exception {
        // Create an anonymous concrete instance of the abstract base class,
        // providing the required getParameterValues implementation.
        JaninoEventEvaluatorBase<SimpleEvent> evaluator = new JaninoEventEvaluatorBase<SimpleEvent>() {
            @Override
            public Map<String, Object> getParameterValues(SimpleEvent event) {
                // No extra parameters are needed for the expression, so return an empty map.
                return Collections.emptyMap();
            }
        };

        // Expression that evaluates to true only when the message contains the word "test"
        evaluator.setExpression(
                "event.getMessage() != null && event.getMessage().contains(\"test\")"
        );

        // Initialise the evaluator (compiles the expression)
        evaluator.start();

        // Event that should satisfy the expression
        SimpleEvent matchingEvent = new SimpleEvent("this is a test message");
        assertTrue("Expression should evaluate to true for matching event",
                evaluator.evaluate(matchingEvent));

        // Event that should NOT satisfy the expression
        SimpleEvent nonMatchingEvent = new SimpleEvent("nothing relevant here");
        assertFalse("Expression should evaluate to false for non‑matching event",
                evaluator.evaluate(nonMatchingEvent));

        // Clean up
        evaluator.stop();
    }
}
