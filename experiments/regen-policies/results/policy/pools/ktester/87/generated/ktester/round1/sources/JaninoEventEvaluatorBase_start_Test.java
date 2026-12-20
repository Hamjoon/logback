package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import org.codehaus.janino.ScriptEvaluator;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class JaninoEventEvaluatorBase_start_Test {

    @Mock
    Context // provided by MockitoExtension
    mockContext;

    /**
     * Holds the evaluator instance created for each test.
     */
    private TestEvaluator evaluator;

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
        // a harmless, well‑formed set of parameters for the successful path
        evaluator = new TestEvaluator(// expression
        "msg.contains(\"test\")", // decorated expression (no extra decoration)
        "msg.contains(\"test\")", // parameter names
        new String[] { "msg" }, // parameter types
        new Class<?>[] { String.class });
        // inject the mocked Context via the public setter defined in ContextAwareBase
        evaluator.setContext(mockContext);
        // a default, well‑formed evaluator – individual tests replace it when needed
        evaluator = new TestEvaluator(// expression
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

    @Test
    void start_initializesScriptEvaluator_andCallsSuperStart() {
        // WHEN
        evaluator.start();
        // THEN
        // the ScriptEvaluator field is package‑private, thus directly accessible
        assertNotNull(evaluator.scriptEvaluator, "scriptEvaluator should be initialised after start()");
        // verify that the super.start() was executed – it sets the started flag.
        // EventEvaluatorBase (the direct super‑class) exposes the protected
        // method isStarted() via reflection for the purpose of this test.
        try {
            java.lang.reflect.Method isStarted = EventEvaluatorBase.class.getDeclaredMethod("isStarted");
            isStarted.setAccessible(true);
            boolean started = (boolean) isStarted.invoke(evaluator);
            assertTrue(started, "super.start() should have marked the evaluator as started");
        } catch (Exception e) {
            fail("Reflection on super class failed: " + e.getMessage());
        }
    }

    @Test
    void start_whenScriptEvaluatorThrows_callsAddError() throws Exception {
        // GIVEN – a subclass that will provoke an exception in the ScriptEvaluator ctor
        TestEvaluator faultyEvaluator = new TestEvaluator("bad expression", "bad expression", // passing null for parameter types forces ScriptEvaluator to throw
        new String[] { "msg" }, null);
        faultyEvaluator.setContext(mockContext);
        // Spy on the evaluator to capture the protected addError(...) call
        TestEvaluator spyEvaluator = Mockito.spy(faultyEvaluator);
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
        // Spy to capture the protected addError(...) call
        TestEvaluator spy = Mockito.spy(badExprEval);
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
        TestEvaluator mismatchEval = new TestEvaluator("msg.length() > 0", "msg.length() > 0", // one name
        new String[] { "msg" }, // zero types → mismatch
        new Class<?>[0]);
        mismatchEval.setContext(mockContext);
        TestEvaluator spy = Mockito.spy(mismatchEval);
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
        TestEvaluator nullExprEval = new TestEvaluator(// expression is null
        null, // decorated expression is null
        null, new String[0], new Class<?>[0]);
        nullExprEval.setContext(mockContext);
        TestEvaluator spy = Mockito.spy(nullExprEval);
        // WHEN
        spy.start();
        // THEN – addError must be invoked with a message containing "null"
        verify(spy, times(1)).addError(argThat(msg -> msg != null && msg.contains("null")), any(Exception.class));
        // AND – scriptEvaluator should stay null
        assertNull(spy.scriptEvaluator, "scriptEvaluator should be null when the expression is null");
        // AND – evaluator must not be marked as started
        assertFalse(isStarted(spy), "Evaluator should not be started when expression is null");
    }
}
