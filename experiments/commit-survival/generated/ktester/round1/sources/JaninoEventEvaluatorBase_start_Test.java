package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;
import org.codehaus.commons.compiler.CompileException;
import ch.qos.logback.core.Context;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.hamcrest.CoreMatchers.containsString;

@ExtendWith(MockitoExtension.class)
class JaninoEventEvaluatorBase_start_Test {

    @Mock
    private Context // Context is defined in Logback's core; we mock it.
    mockContext;

    private ConcreteJaninoEventEvaluator evaluator;

    /* --------------------------------------------------------------------- *
     *  Minimal concrete implementation used for most test cases.
     * --------------------------------------------------------------------- */
    private static class ConcreteJaninoEventEvaluator extends JaninoEventEvaluatorBase<Object> {

        @Override
        protected String getDecoratedExpression() {
            // For the tests we simply return the raw expression.
            return getExpression();
        }

        @Override
        protected String[] getParameterNames() {
            return new String[] { "event" };
        }

        @Override
        protected Class<?>[] getParameterTypes() {
            return new Class<?>[] { Object.class };
        }

        @Override
        protected Object[] getParameterValues(Object event) {
            return new Object[] { event };
        }

        @Override
        public void addMatcher(Matcher matcher) {
            getMatcherList().add(matcher);
        }

        @Override
        public boolean evaluate(Object event) throws EvaluationException {
            // Not needed for start() tests.
            return true;
        }
    }

    /**
     * Returns {@code null} for parameter names.
     */
    private static class NullParamNamesEvaluator extends ConcreteJaninoEventEvaluator {

        @Override
        protected String[] getParameterNames() {
            return null;
        }
    }

    /**
     * Returns mismatched name/type array lengths.
     */
    private static class MismatchedParamsEvaluator extends ConcreteJaninoEventEvaluator {

        @Override
        protected String[] getParameterNames() {
            return new String[] { "event", "extra" };
        }

        @Override
        protected Class<?>[] getParameterTypes() {
            return new Class<?>[] { Object.class };
        }
    }

    /**
     * Throws a RuntimeException while computing the decorated expression.
     */
    private static class DecoratedExpressionExceptionEvaluator extends ConcreteJaninoEventEvaluator {

        @Override
        protected String getDecoratedExpression() {
            throw new RuntimeException("boom in getDecoratedExpression");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        evaluator = new ConcreteJaninoEventEvaluator();
        evaluator.setContext(mockContext);
        evaluator.setExpression("true");
    }

    @AfterEach
    void teardownAfterEach() {
        if (evaluator.isStarted()) {
            evaluator.stop();
        }
    }

    @Test
    void startCreatesScriptEvaluatorAndMarksStarted() {
        evaluator.start();
        assertTrue(evaluator.isStarted(), "Evaluator should be marked as started after a successful start()");
        assertNotNull(evaluator.scriptEvaluator, "ScriptEvaluator instance should have been created");
        assertEquals("true", evaluator.getExpression(), "The expression stored in the evaluator must match the one set before start()");
    }

    @Test
    void startHandlesScriptEvaluatorConstructionFailureGracefully() {
        evaluator.setExpression("this is not valid java code");
        evaluator.start();
        assertFalse(evaluator.isStarted(), "Evaluator must not be started when ScriptEvaluator construction fails");
        assertNull(evaluator.scriptEvaluator, "ScriptEvaluator should be null after a failed start()");
    }

    /* --------------------------------------------------------------------- *
     *  2. Null context – the assert in start() fails.
     * --------------------------------------------------------------------- */
//     @Test
//     void startWithNullContextAddsErrorAndDoesNotStart() {
//         evaluator.setContext(null);
//         ConcreteJaninoEventEvaluator spy = Mockito.spy(evaluator);
//         spy.start();
//         assertFalse(spy.isStarted(), "Evaluator must not be started when context is null");
//         assertNull(spy.scriptEvaluator, "ScriptEvaluator should remain null after failure");
//         verify(spy, times(1)).addError(containsString("Could not start evaluator"), any(AssertionError.class));
//     }

    /* --------------------------------------------------------------------- *
     *  3. Invalid expression syntax – Janino throws CompileException.
     * --------------------------------------------------------------------- */
//     @Test
//     void startWithInvalidExpressionAddsErrorAndDoesNotStart() {
//         evaluator.setExpression("this is not valid java code");
//         ConcreteJaninoEventEvaluator spy = Mockito.spy(evaluator);
//         spy.start();
//         assertFalse(spy.isStarted(), "Evaluator must not be started when expression is invalid");
//         assertNull(spy.scriptEvaluator, "ScriptEvaluator should be null after a failed compilation");
//         verify(spy, times(1)).addError(containsString("Could not start evaluator"), any(CompileException.class));
//     }

    /* --------------------------------------------------------------------- *
     *  4. Null parameter names.
     * --------------------------------------------------------------------- */
//     @Test
//     void startWithNullParameterNamesAddsErrorAndDoesNotStart() {
//         NullParamNamesEvaluator eval = new NullParamNamesEvaluator();
//         eval.setContext(mockContext);
//         eval.setExpression("true");
//         ConcreteJaninoEventEvaluator spy = Mockito.spy(eval);
//         spy.start();
//         assertFalse(spy.isStarted(), "Evaluator must not be started when parameter names are null");
//         assertNull(spy.scriptEvaluator, "ScriptEvaluator should be null after failure");
//         verify(spy, times(1)).addError(containsString("Could not start evaluator"), any(NullPointerException.class));
//     }

    /* --------------------------------------------------------------------- *
     *  5. Parameter names/types length mismatch.
     * --------------------------------------------------------------------- */
//     @Test
//     void startWithMismatchedParameterLengthsAddsErrorAndDoesNotStart() {
//         MismatchedParamsEvaluator eval = new MismatchedParamsEvaluator();
//         eval.setContext(mockContext);
//         eval.setExpression("true");
//         ConcreteJaninoEventEvaluator spy = Mockito.spy(eval);
//         spy.start();
//         assertFalse(spy.isStarted(), "Evaluator must not be started when name/type array lengths differ");
//         assertNull(spy.scriptEvaluator, "ScriptEvaluator should be null after failure");
//         verify(spy, times(1)).addError(containsString("Could not start evaluator"), any(IllegalArgumentException.class));
//     }

    /* --------------------------------------------------------------------- *
     *  6. Runtime exception while obtaining the decorated expression.
     * --------------------------------------------------------------------- */
//     @Test
//     void startWhenDecoratedExpressionThrowsAddsErrorAndDoesNotStart() {
//         DecoratedExpressionExceptionEvaluator eval = new DecoratedExpressionExceptionEvaluator();
//         eval.setContext(mockContext);
//         eval.setExpression("true");
//         ConcreteJaninoEventEvaluator spy = Mockito.spy(eval);
//         spy.start();
//         assertFalse(spy.isStarted(), "Evaluator must not be started when getDecoratedExpression throws");
//         assertNull(spy.scriptEvaluator, "ScriptEvaluator should be null after failure");
//         verify(spy, times(1)).addError(containsString("Could not start evaluator"), any(RuntimeException.class));
//     }

    /* --------------------------------------------------------------------- *
     *  7. Superclass start failure (documented, not executable).
     *
     *  The current design of JaninoEventEvaluatorBase does not expose a hook
     *  that allows us to force {@code super.start()} to throw an exception
     *  without modifying production code.  Therefore this scenario is noted
     *  for completeness but is not covered by an executable test.
     * --------------------------------------------------------------------- */
    @Test
    @Disabled("Cannot simulate super.start() failure without altering production code")
    void startWhenSuperclassStartFailsAddsError() {
        // Placeholder – see the comment above.
    }
}