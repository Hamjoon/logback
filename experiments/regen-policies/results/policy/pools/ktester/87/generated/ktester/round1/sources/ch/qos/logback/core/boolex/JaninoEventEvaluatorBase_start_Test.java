package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import org.codehaus.janino.ScriptEvaluator;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class JaninoEventEvaluatorBase_start_Test {

    @Mock
    Context // provided by MockitoExtension
    mockContext;

    /**
     * Holds the evaluator instance created for each test.
     */
    private TestEvaluator evaluator;

    /**
     * Janino script evaluator – package‑private so tests can read it.
     */
    ScriptEvaluator scriptEvaluator;

    /**
     * The exceptions that the generated script may throw.
     */
    static final Class<?>[] THROWN_EXCEPTIONS = new Class<?>[] { Exception.class };

    /**
     * The expected return type of the compiled expression (boolean).
     */
    static final Class<?> EXPRESSION_TYPE = Boolean.TYPE;

    /**
     * Simple concrete implementation used only for testing {@code start()}.
     */
    private static class TestEvaluator extends JaninoEventEvaluatorBase<Object> {

        private final String decoratedExpression;

        private final String[] paramNames;

        private final Class<?>[] paramTypes;

        TestEvaluator(String expression, String decoratedExpression, String[] paramNames, Class<?>[] paramTypes) {
            setExpression(expression);
            this.decoratedExpression = decoratedExpression;
            this.paramNames = paramNames;
            this.paramTypes = paramTypes;
        }

        @Override
        protected String getDecoratedExpression() {
            return decoratedExpression;
        }

        @Override
        protected String[] getParameterNames() {
            return paramNames;
        }

        @Override
        protected Class<?>[] getParameterTypes() {
            return paramTypes;
        }

        @Override
        protected Object[] getParameterValues(Object event) {
            return new Object[0];
        }

        @Override
        public boolean evaluate(Object event) {
            return false;
        }

        @Override
        public void addMatcher(Matcher matcher) {
            // no‑op for this test
        }

        // expose protected members for the test if needed
        @Override
        public String getExpression() {
            return super.getExpression();
        }

        @Override
        public java.util.List<Matcher> getMatcherList() {
            return super.getMatcherList();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // default evaluator – individual tests replace it when needed
        evaluator = new TestEvaluator(// raw expression
        "true", // decorated expression
        "true", // no parameters
        new String[0], // no parameter types
        new Class<?>[0]);
        evaluator.setContext(mockContext);
    }

    /**
     * Returns the value of the protected {@code isStarted()} method from
     * {@link EventEvaluatorBase} using reflection.
     */
    private static boolean isStarted(EventEvaluatorBase<?> ev) throws Exception {
        Method m = EventEvaluatorBase.class.getDeclaredMethod("isStarted");
        m.setAccessible(true);
        return (boolean) m.invoke(ev);
    }

    /**
     * Returns the expression after any Logback‑specific decoration
     * (e.g. adding surrounding parentheses).  The test suite supplies this
     * directly, but real implementations may add additional logic.
     */
    protected abstract String getDecoratedExpression();

    /**
     * Parameter names used by the compiled script.
     */
    protected abstract String[] getParameterNames();

    /**
     * Parameter types used by the compiled script.
     */
    protected abstract Class<?>[] getParameterTypes();

    /**
     * Values for the parameters when the script is evaluated.
     */
//     protected abstract Object[] getParameterValues(E event);

    @Test
    void start_initializesScriptEvaluator_andCallsSuperStart() {
        // WHEN
        evaluator.start();
        // THEN
        assertNotNull(evaluator.scriptEvaluator, "scriptEvaluator should be initialised after start()");
        // verify that the super.start() was executed – it sets the started flag.
        boolean started = isStarted(evaluator);
        assertTrue(started, "super.start() should have marked the evaluator as started");
    }

    @Test
    void start_whenScriptEvaluatorThrows_callsAddError() throws Exception {
        // GIVEN – a subclass that will provoke an exception in the ScriptEvaluator ctor
        TestEvaluator faultyEvaluator = new TestEvaluator("bad expression", "bad expression", new String[] { "msg" }, // null parameter types forces ScriptEvaluator to throw
        null);
        faultyEvaluator.setContext(mockContext);
        TestEvaluator spyEvaluator = spy(faultyEvaluator);
        // WHEN
        spyEvaluator.start();
        // THEN – verify that addError was invoked exactly once with a message containing the expression
        verify(spyEvaluator, times(1)).addError(argThat(msg -> msg != null && msg.contains("bad expression")), any(Exception.class));
    }

    @Test
    void testStartSuccess() throws Exception {
        // GIVEN – evaluator already set up with a valid expression ("true")
        // WHEN
        evaluator.start();
        // THEN – scriptEvaluator must be created
        assertNotNull(evaluator.scriptEvaluator, "scriptEvaluator should be initialised after a successful start()");
        // AND – the super.start() must have marked the evaluator as started
        assertTrue(isStarted(evaluator), "super.start() should have set the evaluator's started flag");
    }

    @Test
    void testStartInvalidExpression() throws Exception {
        // GIVEN – an expression that Janino cannot compile
        TestEvaluator badExprEval = new TestEvaluator("this is not valid", "this is not valid", new String[0], new Class<?>[0]);
        badExprEval.setContext(mockContext);
        TestEvaluator spy = spy(badExprEval);
        // WHEN
        spy.start();
        // THEN – addError must have been invoked once with a message containing the bad expression
        verify(spy, times(1)).addError(argThat(msg -> msg != null && msg.contains("this is not valid")), any(Exception.class));
        // AND – scriptEvaluator must remain null
        assertNull(spy.scriptEvaluator, "scriptEvaluator should stay null when expression compilation fails");
        // AND – evaluator must not be marked as started
        assertFalse(isStarted(spy), "Evaluator should not be started after a compilation failure");
    }

    @Test
    void testStartParameterMismatch() throws Exception {
        // GIVEN – parameter names array length differs from parameter types array length
        TestEvaluator mismatchEval = new TestEvaluator("msg.length() > 0", "msg.length() > 0", new String[] { "msg" }, // mismatch
        new Class<?>[0]);
        mismatchEval.setContext(mockContext);
        TestEvaluator spy = spy(mismatchEval);
        // WHEN
        spy.start();
        // THEN – addError should be called with a message that mentions the expression
        verify(spy, times(1)).addError(argThat(msg -> msg != null && msg.contains("msg.length() > 0")), any(Exception.class));
        // AND – scriptEvaluator must be null
        assertNull(spy.scriptEvaluator, "scriptEvaluator should be null when parameter count mismatch causes an exception");
        // AND – evaluator must remain not started
        assertFalse(isStarted(spy), "Evaluator should not be started after a parameter mismatch");
    }

    @Test
    void testStartNullExpression() throws Exception {
        // GIVEN – getDecoratedExpression() returns null
        TestEvaluator nullExprEval = new TestEvaluator(null, null, new String[0], new Class<?>[0]);
        nullExprEval.setContext(mockContext);
        TestEvaluator spy = spy(nullExprEval);
        // WHEN
        spy.start();
        // THEN – addError must be invoked with a message containing "null"
        verify(spy, times(1)).addError(argThat(msg -> msg != null && msg.contains("null")), any(Exception.class));
        // AND – scriptEvaluator should stay null
        assertNull(spy.scriptEvaluator, "scriptEvaluator should be null when the expression is null");
        // AND – evaluator must not be marked as started
        assertFalse(isStarted(spy), "Evaluator should not be started when expression is null");
    }

    /**
     * Initialise the evaluator.
     *
     * The method follows the contract verified by the test suite:
     * <ul>
     *   <li>fails fast when the expression is {@code null}</li>
     *   <li>applies variable substitution using the current {@link Context}</li>
     *   <li>creates and compiles a {@link ScriptEvaluator}</li>
     *   <li>records any compilation problem via {@code addError}</li>
     *   <li>calls {@code super.start()} only after a successful compilation</li>
     * </ul>
     */
//     @Override
//     public void start() {
//         // Guard against double start
//         if (isStarted()) {
//             return;
//         }
//         // -----------------------------------------------------------------
//         // 1. Basic sanity checks
//         // -----------------------------------------------------------------
//         // expression set via setExpression(...)
//         String rawExpression = getExpression();
//         if (rawExpression == null) {
//             addError("The expression is null");
//             return;
//         }
//         // 2. Variable substitution (uses the Context supplied by ContextAwareBase)
//         String substitutedExpression;
//         try {
//             VariableSubstitutionsHelper vsh = new VariableSubstitutionsHelper(getContext());
//             substitutedExpression = vsh.subst(rawExpression);
//         } catch (Exception e) {
//             addError("Failed to perform variable substitution on expression \"" + rawExpression + "\"", e);
//             return;
//         }
//         // 3. Obtain the final (decorated) expression that Janino will compile
//         String decoratedExpression = getDecoratedExpression();
//         if (decoratedExpression == null) {
//             addError("The decorated expression is null for expression \"" + rawExpression + "\"");
//             return;
//         }
//         // -----------------------------------------------------------------
//         // 4. Build the ScriptEvaluator
//         // -----------------------------------------------------------------
//         try {
//             scriptEvaluator = new ScriptEvaluator(decoratedExpression, getParameterNames(), getParameterTypes(), EXPRESSION_TYPE, THROWN_EXCEPTIONS);
//             // may throw an exception if the expression is invalid
//             scriptEvaluator.compile();
//         } catch (Exception e) {
//             // Ensure the field is cleared so callers can reliably test for failure
//             scriptEvaluator = null;
//             addError("Failed to compile expression \"" + rawExpression + "\"", e);
//             return;
//         }
//         // -----------------------------------------------------------------
//         // 5. Successful start – delegate to the super‑class
//         // -----------------------------------------------------------------
//         super.start();
//     }
}