package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link JaninoEventEvaluatorBase#evaluate(Object)}.
 */
public class JaninoEventEvaluatorBase_evaluate_2_STest {

    /**
     * Verifies that a compiled Janino expression is evaluated correctly.
     * The test creates a concrete subclass of {@link JaninoEventEvaluatorBase},
     * supplies simple boolean literals as expressions, starts the evaluator
     * (which triggers compilation), and checks the returned values.
     */
    @Test
    public void testEvaluate() throws EvaluationException {
        // --- evaluator that always returns true ---
        TestEvaluator trueEval = new TestEvaluator();
        trueEval.setContext(Mockito.mock(Context.class));
        trueEval.setExpression("true");   // Janino expression returning a boolean literal
        trueEval.start();                 // compiles the expression
        assertTrue("Expression \"true\" should evaluate to true", trueEval.evaluate(new Object()));

        // --- evaluator that always returns false ---
        TestEvaluator falseEval = new TestEvaluator();
        falseEval.setContext(Mockito.mock(Context.class));
        falseEval.setExpression("false"); // Janino expression returning a boolean literal
        falseEval.start();                // compiles the expression
        assertFalse("Expression \"false\" should evaluate to false", falseEval.evaluate(new Object()));
    }

    /**
     * Minimal concrete implementation of {@link JaninoEventEvaluatorBase}
     * required for the test.  It declares the event type as {@link Object}
     * and provides the necessary {@code getEventClass()} and
     * {@code getParameterValues(Object)} implementations.
     */
    private static class TestEvaluator extends JaninoEventEvaluatorBase<Object> {
        @Override
        public Class<Object> getEventClass() {
            return Object.class;
        }

        /**
         * Janino expressions used in this test do not reference any parameters,
         * so we simply return an empty array.
         */
        @Override
        protected Object[] getParameterValues(Object event) {
            return new Object[0];
        }
    }
}
