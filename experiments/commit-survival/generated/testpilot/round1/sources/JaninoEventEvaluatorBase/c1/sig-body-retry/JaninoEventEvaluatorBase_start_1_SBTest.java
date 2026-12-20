package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code start()} method of {@link JaninoEventEvaluatorBase}.
 */
public class JaninoEventEvaluatorBase_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // Create a concrete instance of the abstract JaninoEventEvaluatorBase.
        // -----------------------------------------------------------------
        JaninoEventEvaluatorBase evaluator = new JaninoEventEvaluatorBase() {
            @Override
            protected String getDecoratedExpression() {
                // a trivial, syntactically correct Janino expression
                return "return true;";
            }

            @Override
            protected String[] getParameterNames() {
                return new String[] { "event" };
            }

            @Override
            protected Class[] getParameterTypes() {
                return new Class[] { Object.class };
            }

            @Override
            protected Object[] getParameterValues(Object event) {
                // provide the actual parameter values for the compiled script
                return new Object[] { event };
            }
        };

        // --------------------------------------------------------------
        // Provide a (mocked) Context – the start() method asserts it non‑null.
        // --------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        evaluator.setContext(mockContext);

        // --------------------------------------------------------------
        // Set an expression – the base class stores it and the start()
        // method uses it only for error reporting, so any value works.
        // --------------------------------------------------------------
        evaluator.setExpression("true");

        // --------------------------------------------------------------
        // Invoke the method under test.
        // --------------------------------------------------------------
        evaluator.start();

        // --------------------------------------------------------------
        // Verify that the evaluator is marked as started.
        // --------------------------------------------------------------
        assertTrue("Evaluator should be started", evaluator.isStarted());

        // --------------------------------------------------------------
        // Verify that a ScriptEvaluator instance has been created.
        // --------------------------------------------------------------
        java.lang.reflect.Field scriptEvalField = JaninoEventEvaluatorBase.class
                .getDeclaredField("scriptEvaluator");
        scriptEvalField.setAccessible(true);
        Object scriptEval = scriptEvalField.get(evaluator);
        assertNotNull("scriptEvaluator should have been instantiated", scriptEval);
    }
}
