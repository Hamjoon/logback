package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link JaninoEventEvaluatorBase#evaluate(Object)}.
 */
public class JaninoEventEvaluatorBase_evaluate_2_SBTest {

    /**
     * Minimal concrete implementation of {@link JaninoEventEvaluatorBase}
     * that supplies empty parameter lists and types.
     */
    private static class TestEvaluator extends JaninoEventEvaluatorBase<Object> {
        @Override
        protected Object[] getParameterValues(Object event) {
            // No parameters are needed for the test.
            return new Object[0];
        }

        @Override
        protected Class<?>[] getParameterTypes() {
            // No parameters → empty type array.
            return new Class[0];
        }
    }

    @Test
    public void testEvaluate() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify normal operation when the evaluator is started.
        // --------------------------------------------------------------------
        TestEvaluator evaluator = new TestEvaluator();
        evaluator.setName("test-evaluator");

        // Mock the script evaluator that JaninoEventEvaluatorBase delegates to.
        // JaninoScriptEvaluator is package‑private, but this test resides in the
        // same package, so we can refer to it without an import.
        JaninoScriptEvaluator mockScript = Mockito.mock(JaninoScriptEvaluator.class);
        // The field is protected, so we can assign it directly.
        evaluator.scriptEvaluator = mockScript;

        // Start the evaluator – this sets the internal started flag.
        evaluator.start();
        assertTrue("Evaluator should be started", evaluator.isStarted());

        // Configure the mock to return Boolean.TRUE.
        Mockito.when(mockScript.evaluate(Mockito.any()))
               .thenReturn(Boolean.TRUE);

        // The evaluate method should return the Boolean result from the script.
        assertTrue("evaluate() should return true as supplied by the script",
                evaluator.evaluate(new Object()));

        // --------------------------------------------------------------------
        // 2. Verify that calling evaluate() while stopped throws IllegalStateException.
        // --------------------------------------------------------------------
        evaluator.stop();
        assertFalse("Evaluator should be stopped", evaluator.isStarted());

        try {
            evaluator.evaluate(new Object());
            fail("Expected IllegalStateException when evaluator is stopped");
        } catch (IllegalStateException ise) {
            assertThat(ise.getMessage(),
                    Matchers.containsString("Evaluator [test-evaluator] was called in stopped state"));
        }

        // --------------------------------------------------------------------
        // 3. Verify that a script exception is wrapped in EvaluationException
        //    and that the evaluator stops after reaching the error threshold.
        // --------------------------------------------------------------------
        evaluator.start(); // restart for the error scenario
        assertTrue(evaluator.isStarted());

        // Make the mock throw a RuntimeException to simulate a script failure.
        Mockito.when(mockScript.evaluate(Mockito.any()))
               .thenThrow(new RuntimeException("script failure"));

        // First failure – should throw EvaluationException but not stop yet.
        try {
            evaluator.evaluate(new Object());
            fail("Expected EvaluationException due to script error");
        } catch (EvaluationException ee) {
            assertThat(ee.getMessage(),
                    Matchers.containsString("Evaluator [test-evaluator] caused an exception"));
        }
        assertTrue("Evaluator should still be started after first error", evaluator.isStarted());

        // Trigger enough failures to exceed the internal ERROR_THRESHOLD (default 5).
        // We invoke evaluate repeatedly until the evaluator stops.
        for (int i = 0; i < 5; i++) {
            try {
                evaluator.evaluate(new Object());
            } catch (EvaluationException ignored) {
                // ignore – we only care about the side‑effect on the evaluator state
            }
        }
        assertFalse("Evaluator should have stopped after exceeding error threshold",
                evaluator.isStarted());
    }
}
