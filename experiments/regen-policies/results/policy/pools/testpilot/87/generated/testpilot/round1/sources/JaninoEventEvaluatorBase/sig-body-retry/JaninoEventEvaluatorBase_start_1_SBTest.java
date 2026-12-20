package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.ScriptEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests the {@code start()} method of {@link JaninoEventEvaluatorBase}.
 */
public class JaninoEventEvaluatorBase_start_1_SBTest {

    @Test
    public void testStart() {
        // Arrange: create a concrete evaluator and initialise required fields
        TestEvaluator evaluator = new TestEvaluator();
        Context mockContext = Mockito.mock(Context.class);
        evaluator.setContext(mockContext);
        evaluator.setExpression("return true;");   // a trivial, syntactically correct expression

        // Act: invoke the method under test
        evaluator.start();

        // Assert: a ScriptEvaluator must have been created
        try {
            java.lang.reflect.Field f = JaninoEventEvaluatorBase.class.getDeclaredField("scriptEvaluator");
            f.setAccessible(true);
            Object scriptEvaluator = f.get(evaluator);
            assertNotNull("scriptEvaluator should be initialised by start()", scriptEvaluator);
            assertThat("scriptEvaluator should be an instance of ScriptEvaluator",
                    scriptEvaluator, instanceOf(ScriptEvaluator.class));
        } catch (Exception e) {
            fail("Reflection on scriptEvaluator failed: " + e);
        }

        // Assert: the evaluator must be marked as started (LifeCycleBase behaviour)
        assertTrue("Evaluator should be started after successful start()", evaluator.isStarted());
    }

    /**
     * Minimal concrete implementation of {@link JaninoEventEvaluatorBase}
     * required for testing. All abstract methods are supplied with
     * trivial, valid return values.
     */
    private static class TestEvaluator extends JaninoEventEvaluatorBase {

        @Override
        protected String getDecoratedExpression() {
            // For the test we simply return the raw expression unchanged.
            return getExpression();
        }

        @Override
        protected String[] getParameterNames() {
            // No parameters are needed for the simple expression used in the test.
            return new String[0];
        }

        @Override
        protected Class<?>[] getParameterTypes() {
            // Corresponding empty parameter type array.
            return new Class<?>[0];
        }

        @Override
        protected Object[] getParameterValues(Object event) {
            // No parameters, so return an empty array.
            return new Object[0];
        }
    }
}
