package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

/**
 * Test for {@link JaninoEventEvaluatorBase#start()}.
 */
public class JaninoEventEvaluatorBase_start_1_STest {

    @Test
    public void testStart() {
        // Create a concrete instance of the abstract base class
        JaninoEventEvaluatorBase<Object> evaluator = new JaninoEventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub – the actual expression will be compiled and used at runtime
                return false;
            }

            @Override
            public Map<String, Object> getParameterValues(Object event) {
                // No parameters are needed for this test
                return Collections.emptyMap();
            }
        };

        // Mock a Logback Context and its StatusManager to avoid NPEs inside start()
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        evaluator.setContext(mockContext);

        // Provide a valid Janino expression – it must be a Java statement that returns a boolean
        evaluator.setExpression("return true;");

        // Invoke the method under test
        evaluator.start();

        // Verify that the component reports itself as started
        assertTrue("Evaluator should be started after a valid expression", evaluator.isStarted());

        // Verify that the compiled expression field has been populated (via reflection)
        try {
            java.lang.reflect.Field compiledField = JaninoEventEvaluatorBase.class
                    .getDeclaredField("compiledExpression");
            compiledField.setAccessible(true);
            Object compiled = compiledField.get(evaluator);
            assertNotNull("Compiled expression should not be null after start()", compiled);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection on compiledExpression failed: " + e.getMessage());
        }
    }
}
