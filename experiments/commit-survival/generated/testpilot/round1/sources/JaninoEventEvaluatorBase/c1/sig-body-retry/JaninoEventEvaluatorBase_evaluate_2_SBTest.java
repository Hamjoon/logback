package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase.JaninoScriptEvaluator;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link JaninoEventEvaluatorBase#evaluate(Object)}.
 * The test covers:
 * <ul>
 *   <li>Calling {@code evaluate} while the evaluator is not started – expects {@link IllegalStateException}.</li>
 *   <li>Successful evaluation when the underlying script evaluator returns {@code true}.</li>
 *   <li>Propagation of a script evaluation failure as {@link EvaluationException}.</li>
 * </ul>
 */
public class JaninoEventEvaluatorBase_evaluate_2_SBTest {

    @Test
    public void testEvaluate() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a mock JaninoScriptEvaluator that returns Boolean.TRUE
        // --------------------------------------------------------------------
        JaninoScriptEvaluator successMock = Mockito.mock(JaninoScriptEvaluator.class);
        Mockito.when(successMock.evaluate(Mockito.any(Object[].class))).thenReturn(Boolean.TRUE);

        // --------------------------------------------------------------------
        // 2. Create a concrete evaluator (anonymous subclass) that supplies
        //    an empty parameter array for any event and declares no parameter types.
        // --------------------------------------------------------------------
        JaninoEventEvaluatorBase<Object> evaluator = new JaninoEventEvaluatorBase<Object>() {
            @Override
            protected Object[] getParameterValues(Object event) {
                // No parameters are needed for this simple test.
                return new Object[0];
            }

            @Override
            protected Class<?>[] getParameterTypes() {
                // No parameters → empty type array.
                return new Class<?>[0];
            }
        };

        // --------------------------------------------------------------------
        // 3. Inject the mock script evaluator via reflection (the field is
        //    package‑private in the original source).
        // --------------------------------------------------------------------
        Field scriptField = JaninoEventEvaluatorBase.class.getDeclaredField("scriptEvaluator");
        scriptField.setAccessible(true);
        scriptField.set(evaluator, successMock);

        // --------------------------------------------------------------------
        // 4. Verify that calling evaluate() before start() throws
        //    IllegalStateException.
        // --------------------------------------------------------------------
        try {
            evaluator.evaluate(new Object());
            fail("Expected IllegalStateException when evaluator is not started");
        } catch (IllegalStateException ignored) {
            // Expected path
        }

        // --------------------------------------------------------------------
        // 5. Start the evaluator and perform a successful evaluation.
        // --------------------------------------------------------------------
        evaluator.start();
        boolean result = evaluator.evaluate(new Object());
        assertTrue("Evaluation should return true", result);
        // Verify that the script evaluator was invoked with the empty array.
        Mockito.verify(successMock).evaluate(Mockito.eq(new Object[0]));

        // --------------------------------------------------------------------
        // 6. Replace the script evaluator with a mock that throws an exception
        //    to test the error‑handling path.
        // --------------------------------------------------------------------
        JaninoScriptEvaluator failingMock = Mockito.mock(JaninoScriptEvaluator.class);
        Mockito.when(failingMock.evaluate(Mockito.any(Object[].class)))
               .thenThrow(new RuntimeException("simulated script failure"));
        scriptField.set(evaluator, failingMock);

        try {
            evaluator.evaluate(new Object());
            fail("Expected EvaluationException when the script evaluator throws");
        } catch (EvaluationException ee) {
            // The exception message should contain the evaluator name placeholder.
            assertThat(ee.getMessage(), Matchers.containsString("Evaluator"));
            // The cause should be the original RuntimeException.
            assertThat(ee.getCause(), Matchers.instanceOf(RuntimeException.class));
            assertThat(ee.getCause().getMessage(), Matchers.equalTo("simulated script failure"));
        }
    }
}
