package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase.ScriptEvaluator;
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
     * A minimal concrete evaluator that returns an empty parameter array.
     */
    private static class TestEvaluator extends JaninoEventEvaluatorBase<Object> {

        @Override
        protected Object[] getParameterValues(Object event) {
            return new Object[0];
        }

        @Override
        protected Class<?>[] getParameterTypes() {
            return new Class<?>[0];
        }

        /** expose the protected {@code scriptEvaluator} field for test setup */
        void setScriptEvaluator(ScriptEvaluator se) {
            this.scriptEvaluator = se;
        }
    }

    @Test
    public void testEvaluate() throws Exception {
        // -----------------------------------------------------------------
        // 1) Normal successful evaluation – script returns Boolean.TRUE
        // -----------------------------------------------------------------
        TestEvaluator successEval = new TestEvaluator();
        successEval.setName("successEval");
        ScriptEvaluator successSe = Mockito.mock(ScriptEvaluator.class);
        Mockito.when(successSe.evaluate(Mockito.any())).thenReturn(Boolean.TRUE);
        successEval.setScriptEvaluator(successSe);
        successEval.start();

        assertTrue("evaluate should return true when script returns Boolean.TRUE",
                successEval.evaluate(new Object()));

        // -----------------------------------------------------------------
        // 2) EvaluationException wrapping a runtime exception from the script
        // -----------------------------------------------------------------
        RuntimeException scriptFailure = new RuntimeException("script boom");
        ScriptEvaluator failingSe = Mockito.mock(ScriptEvaluator.class);
        Mockito.when(failingSe.evaluate(Mockito.any())).thenThrow(scriptFailure);

        TestEvaluator failingEval = new TestEvaluator();
        failingEval.setName("failingEval");
        failingEval.setScriptEvaluator(failingSe);
        failingEval.start();

        try {
            failingEval.evaluate(new Object());
            fail("Expected EvaluationException to be thrown");
        } catch (EvaluationException ee) {
            assertThat("Cause of EvaluationException must be the original script exception",
                    ee.getCause(), Matchers.sameInstance(scriptFailure));
        }

        // -----------------------------------------------------------------
        // 3) After reaching the error threshold the evaluator should stop
        // -----------------------------------------------------------------
        // The threshold is defined in JaninoEventEvaluatorBase as ERROR_THRESHOLD = 5
        TestEvaluator thresholdEval = new TestEvaluator();
        thresholdEval.setName("thresholdEval");
        thresholdEval.setScriptEvaluator(failingSe);
        thresholdEval.start();

        // invoke evaluate enough times to exceed the threshold
        for (int i = 0; i < 6; i++) {
            try {
                thresholdEval.evaluate(new Object());
            } catch (EvaluationException ignored) {
                // ignore – we only care about the side‑effect on the evaluator state
            }
        }

        assertFalse("Evaluator must be stopped after exceeding the error threshold",
                thresholdEval.isStarted());
    }
}
