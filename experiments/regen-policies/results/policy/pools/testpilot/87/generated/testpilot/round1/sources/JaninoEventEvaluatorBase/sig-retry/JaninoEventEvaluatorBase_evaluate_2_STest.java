package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link JaninoEventEvaluatorBase#evaluate(Object)}.
 */
public class JaninoEventEvaluatorBase_evaluate_2_STest {

    // Simple POJO used as the event type for the evaluator
    public static class MyEvent {
        private final int value;

        public MyEvent(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    // Concrete evaluator that works with MyEvent
    public static class MyEvaluator extends JaninoEventEvaluatorBase<MyEvent> {

        /**
         * The expression compiled by Janino expects a single parameter named "event".
         */
        @Override
        protected String[] getParameterNames() {
            return new String[] { "event" };
        }

        /**
         * Supplies the actual parameter values for the compiled expression.
         */
        @Override
        protected Object[] getParameterValues(MyEvent event) {
            return new Object[] { event };
        }
    }

    @Test
    public void testEvaluate() throws EvaluationException {
        // Create an evaluator that returns true when event.value > 10
        MyEvaluator evaluator = new MyEvaluator();
        evaluator.setExpression("event.getValue() > 10");
        // JaninoEventEvaluatorBase implements LifeCycle, so we must start it
        evaluator.start();

        // Event that satisfies the expression
        MyEvent eventTrue = new MyEvent(15);
        assertTrue("Expression should evaluate to true for value 15", evaluator.evaluate(eventTrue));

        // Event that does NOT satisfy the expression
        MyEvent eventFalse = new MyEvent(5);
        assertFalse("Expression should evaluate to false for value 5", evaluator.evaluate(eventFalse));

        // Clean up
        evaluator.stop();
    }
}
