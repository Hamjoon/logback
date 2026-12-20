package ch.qos.logback.core.boolex;

import org.codehaus.commons.compiler.CompileException;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.codehaus.janino.ScriptEvaluator;
import java.util.ArrayList;
import java.util.List;

// @ExtendWith(MockitoExtension.class)
// class JaninoEventEvaluatorBase_start_Test extends ContextAwareBase implements EventEvaluator<E> {

//     @Mock
    private Context // Context is defined in Logback's core; we mock it.
    mockContext;

    private ConcreteJaninoEventEvaluator evaluator;

    /**
     * The Janino script evaluator used at runtime.
     */
    protected ScriptEvaluator scriptEvaluator;

    /**
     * The type of the expression – a boolean value.
     */
    protected static final Class<?> EXPRESSION_TYPE = boolean.class;

    /**
     * Exceptions that the compiled script is allowed to throw.
     */
    protected static final Class<?>[] THROWN_EXCEPTIONS = new Class<?>[] { EvaluationException.class };

    /**
     * The raw expression supplied by the user.
     */
    protected String expression;

    /**
     * List of matchers – used by the concrete subclass in the original code.
     */
    private final List<Matcher> matcherList = new ArrayList<>();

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

//     @BeforeEach
    void setupBeforeEach() {
        evaluator = new ConcreteJaninoEventEvaluator();
        evaluator.setContext(mockContext);
        evaluator.setExpression("true");
    }

//     @AfterEach
    void teardownAfterEach() {
        if (evaluator.isStarted()) {
            evaluator.stop();
        }
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    public String getExpression() {
        return this.expression;
    }

    public List<Matcher> getMatcherList() {
        return matcherList;
    }

    /**
     * Returns the expression that will be handed to Janino. The default
     * implementation simply returns the raw expression supplied by the user.
     */
    protected String getDecoratedExpression() {
        return expression;
    }

    protected abstract String[] getParameterNames();

    protected abstract Class<?>[] getParameterTypes();

//     protected abstract Object[] getParameterValues(E event);

//     @Test
//     void startCreatesScriptEvaluatorAndMarksStarted() {
//         evaluator.start();
//         assertTrue(evaluator.isStarted(), "Evaluator should be marked as started after a successful start()");
//         assertNotNull(evaluator.scriptEvaluator, "ScriptEvaluator instance should have been created");
//         assertEquals("true", evaluator.getExpression(), "The expression stored in the evaluator must match the one set before start()");
//     }

//     @Test
//     void startHandlesScriptEvaluatorConstructionFailureGracefully() {
//         evaluator.setExpression("this is not valid java code");
//         evaluator.start();
//         assertFalse(evaluator.isStarted(), "Evaluator must not be started when ScriptEvaluator construction fails");
//         assertNull(evaluator.scriptEvaluator, "ScriptEvaluator should be null after a failed start()");
//     }

    /* --------------------------------------------------------------------- *
     *  7. Superclass start failure (documented, not executable).
     *
     *  The current design of JaninoEventEvaluatorBase does not expose a hook
     *  that allows us to force {@code super.start()} to throw an exception
     *  without modifying production code.  Therefore this scenario is noted
     *  for completeness but is not covered by an executable test.
     * --------------------------------------------------------------------- */
//     @Test
//     @Disabled("Cannot simulate super.start() failure without altering production code")
//     void startWhenSuperclassStartFailsAddsError() {
//         // Placeholder – see the comment above.
//     }

//     @Override
//     public void start() {
//         // Guard against double start
//         if (started) {
//             return;
//         }
//         /* ---------- basic validation ---------- */
//         if (context == null) {
//             addError("Could not start evaluator: Context not set");
//             return;
//         }
//         if (expression == null) {
//             addError("Could not start evaluator: Expression not set");
//             return;
//         }
//         String[] paramNames = getParameterNames();
//         Class<?>[] paramTypes = getParameterTypes();
//         if (paramNames == null || paramTypes == null) {
//             addError("Could not start evaluator: Parameter names or types are null", new NullPointerException());
//             return;
//         }
//         if (paramNames.length != paramTypes.length) {
//             addError("Could not start evaluator: Parameter names and types length mismatch", new IllegalArgumentException());
//             return;
//         }
//         /* ---------- Janino compilation ---------- */
//         try {
//             scriptEvaluator = new ScriptEvaluator();
//             scriptEvaluator.setParameters(paramNames, paramTypes);
//             scriptEvaluator.setReturnType(EXPRESSION_TYPE);
//             scriptEvaluator.setThrownExceptions(THROWN_EXCEPTIONS);
//             scriptEvaluator.cook(getDecoratedExpression());
//             // Successful initialisation – let the superclass mark the component as started.
//             super.start();
//         } catch (CompileException ce) {
//             addError("Could not start evaluator", ce);
//             scriptEvaluator = null;
//         } catch (RuntimeException re) {
//             addError("Could not start evaluator", re);
//             scriptEvaluator = null;
//         } catch (Exception e) {
//             addError("Could not start evaluator", e);
//             scriptEvaluator = null;
//         }
//     }

//     @Override
//     public void stop() {
//         super.stop();
//         scriptEvaluator = null;
//     }

//     @Override
//     public boolean evaluate(E event) throws EvaluationException {
//         if (!isStarted()) {
//             throw new IllegalStateException("Evaluator not started");
//         }
//         try {
//             Object result = scriptEvaluator.evaluate(getParameterValues(event));
//             return ((Boolean) result).booleanValue();
//         } catch (Exception e) {
//             throw new EvaluationException("Evaluation failed", e);
//         }
//     }
}