package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import org.codehaus.janino.ExpressionEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JaninoEventEvaluatorBase_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Create a concrete instance of the abstract base class.
        // The abstract methods evaluate(...) and getParameterValues(...) are
        // implemented with trivial behaviour because the test only verifies
        // the start‑up logic (compilation of the expression).
        JaninoEventEvaluatorBase evaluator = new JaninoEventEvaluatorBase() {
            @Override
            public boolean evaluate(Object event) {
                // The actual evaluation logic is irrelevant for this test.
                return false;
            }

            @Override
            public Object[] getParameterValues(Object event) {
                // No parameters are used in the test expression, so an empty
                // array is sufficient.
                return new Object[0];
            }
        };

        // Mock a Context (required by the base class).
        Context mockContext = Mockito.mock(Context.class);
        evaluator.setContext(mockContext);

        // Supply a simple, valid Janino expression.
        evaluator.setExpression("return true;");

        // Invoke the method under test.
        evaluator.start();

        // Verify that the evaluator reports itself as started.
        assertTrue("Evaluator should be started after a successful start()", evaluator.isStarted());

        // Verify that the internal Janino ExpressionEvaluator has been created.
        // (the field is named 'evaluator' in JaninoEventEvaluatorBase)
        Field compiledField = JaninoEventEvaluatorBase.class.getDeclaredField("evaluator");
        compiledField.setAccessible(true);
        Object compiled = compiledField.get(evaluator);
        assertNotNull("Compiled ExpressionEvaluator should not be null after start()", compiled);
        assertTrue("Compiled object should be an instance of ExpressionEvaluator",
                compiled instanceof ExpressionEvaluator);
    }
}
