package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.codehaus.janino.ScriptEvaluator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JaninoEventEvaluatorBase_evaluate_Test {

    /**
     * Mocked Janino script evaluator used by the concrete test subclass.
     */
    @Mock
    ScriptEvaluator scriptEvaluatorMock;

    /**
     * Instance of the concrete test evaluator.
     */
    TestEvaluator evaluator;

    /**
     * Concrete evaluator used in most tests. It extends the abstract
     * {@link JaninoEventEvaluatorBase} and supplies the minimal behaviour
     * required for the tests.
     *
     * <p>Lifecycle handling ({@code start()}, {@code stop()}, {@code isStarted()})
     * is overridden so that the evaluator can be started without a real Logback
     * {@code Context}. The overridden methods manage a simple {@code boolean}
     * flag that the {@code evaluate} method checks.</p>
     */
    static class TestEvaluator extends JaninoEventEvaluatorBase<String> {

        /**
         * Simple expression – not used by the tests but required for start().
         */
        private final String expression;

        /**
         * Lifecycle flag used instead of the one provided by the base class.
         */
        private boolean started = false;

        TestEvaluator(String expression) {
            this.expression = expression;
        }

        /**
         * Expose the protected {@code scriptEvaluator} field for test wiring.
         */
        void setScriptEvaluator(ScriptEvaluator se) {
            this.scriptEvaluator = se;
        }

        @Override
        protected String getDecoratedExpression() {
            // No decoration needed for the test.
            return expression;
        }

        @Override
        public String getExpression() {
            return expression;
        }

        @Override
        protected String[] getParameterNames() {
            return new String[] { "event" };
        }

        @Override
        protected Class<?>[] getParameterTypes() {
            return new Class<?>[] { String.class };
        }

        @Override
        protected Object[] getParameterValues(String event) {
            return new Object[] { event };
        }

        @Override
        public void setExpression(String expression) {
            // No‑op – the constructor already supplies the expression.
        }

        /* ----------------------------------------------------------------- */
        /**
         * Start the evaluator. The real implementation performs script
         * compilation, which is unnecessary for the unit tests. We simply
         * mark the component as started.
         */
        @Override
        public void start() {
            // The base implementation would try to compile the expression and may
            // fail because we have no real Context. Skipping it keeps the tests
            // focused on evaluate().
            this.started = true;
        }

        /**
         * Stop the evaluator and clear the started flag.
         */
        @Override
        public void stop() {
            this.started = false;
            // keep any base‑class cleanup behaviour.
            super.stop();
        }

        /**
         * Return the overridden started flag.
         */
        @Override
        public boolean isStarted() {
            return this.started;
        }
    }

    /**
     * Subclass that deliberately throws from {@code getParameterValues}.
     */
    static class ThrowingParameterEvaluator extends TestEvaluator {

        ThrowingParameterEvaluator(String expression) {
            super(expression);
        }

        @Override
        protected Object[] getParameterValues(String event) {
            throw new RuntimeException("parameter extraction failed");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh evaluator for each test and inject the mocked ScriptEvaluator.
        evaluator = new TestEvaluator("true");
        evaluator.setScriptEvaluator(scriptEvaluatorMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the evaluator is stopped after each test to avoid side‑effects.
        if (evaluator.isStarted()) {
            evaluator.stop();
        }
    }

    /**
     * Parameter provider for true / false script results.
     */
    private static Stream<Arguments> scriptBooleanProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, true, "script returns Boolean.TRUE"), Arguments.of(Boolean.FALSE, false, "script returns Boolean.FALSE"));
    }

    @Test
    void evaluate_whenEvaluatorNotStarted_throwsIllegalStateException() {
        // Evaluator is freshly constructed and not started.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> evaluator.evaluate("anyEvent"));
        assertTrue(ex.getMessage().contains("was called in stopped state"));
    }

    @Test
    void evaluate_whenScriptReturnsTrue_returnsTrue() throws Exception {
        // Arrange: script evaluator returns Boolean.TRUE.
        when(scriptEvaluatorMock.evaluate(any(Object[].class))).thenReturn(Boolean.TRUE);
        // Act: start the evaluator and invoke evaluate().
        evaluator.start();
        boolean result = evaluator.evaluate("someEvent");
        // Assert: the result mirrors the script's return value.
        assertTrue(result);
        verify(scriptEvaluatorMock, times(1)).evaluate(any(Object[].class));
    }

    @Test
    void evaluate_whenScriptThrowsException_evaluationExceptionIsPropagated() throws Exception {
        // Arrange: script evaluator throws a generic exception.
        when(scriptEvaluatorMock.evaluate(any(Object[].class))).thenThrow(new RuntimeException("script failure"));
        evaluator.start();
        EvaluationException ee = assertThrows(EvaluationException.class, () -> evaluator.evaluate("event"));
        assertTrue(ee.getMessage().contains("caused an exception"));
        assertTrue(ee.getCause() instanceof RuntimeException);
        assertEquals("script failure", ee.getCause().getMessage());
    }

    @Test
    void evaluate_errorCountReachesThreshold_stopsEvaluator() throws Exception {
        // Arrange: script evaluator always throws.
        when(scriptEvaluatorMock.evaluate(any(Object[].class))).thenThrow(new RuntimeException("boom"));
        evaluator.start();
        // Trigger the error threshold (ERROR_THRESHOLD = 4).
        for (int i = 0; i < JaninoEventEvaluatorBase.ERROR_THRESHOLD; i++) {
            try {
                evaluator.evaluate("event");
            } catch (EvaluationException ignored) {
                // Expected on each iteration.
            }
        }
        // After reaching the threshold the evaluator must be stopped.
        assertFalse(evaluator.isStarted(), "Evaluator should be stopped after error threshold is reached");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("scriptBooleanProvider")
    void evaluate_whenScriptReturnsBoolean_returnsCorrespondingValue(Boolean scriptResult, boolean expected, String description) throws Exception {
        // Arrange
        when(scriptEvaluatorMock.evaluate(any(Object[].class))).thenReturn(scriptResult);
        evaluator.start();
        // Act
        boolean actual = evaluator.evaluate("event");
        // Assert
        assertEquals(expected, actual, "evaluate should return the boolean value produced by the script");
        verify(scriptEvaluatorMock, times(1)).evaluate(any(Object[].class));
    }

    @Test
    void evaluate_whenScriptThrowsException_underThreshold_throwsEvaluationException() throws Exception {
        // Arrange: script evaluator throws a RuntimeException.
        when(scriptEvaluatorMock.evaluate(any(Object[].class))).thenThrow(new RuntimeException("transient failure"));
        evaluator.start();
        // Act & Assert: first three calls (threshold = 4) should throw EvaluationException
        // but the evaluator must stay started.
        for (int i = 0; i < JaninoEventEvaluatorBase.ERROR_THRESHOLD - 1; i++) {
            EvaluationException ee = assertThrows(EvaluationException.class, () -> evaluator.evaluate("event"));
            assertTrue(ee.getCause() instanceof RuntimeException);
            assertTrue(evaluator.isStarted(), "Evaluator should still be started after error count " + (i + 1));
        }
    }

    @Test
    void evaluate_afterThresholdStopped_throwsIllegalStateException() throws Exception {
        // Arrange: script evaluator always throws.
        when(scriptEvaluatorMock.evaluate(any(Object[].class))).thenThrow(new RuntimeException("boom"));
        evaluator.start();
        // Reach the threshold so the evaluator stops.
        for (int i = 0; i < JaninoEventEvaluatorBase.ERROR_THRESHOLD; i++) {
            try {
                evaluator.evaluate("event");
            } catch (EvaluationException ignored) {
            }
        }
        assertFalse(evaluator.isStarted(), "Evaluator must be stopped after threshold");
        // Subsequent call should detect stopped state first.
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> evaluator.evaluate("event"));
        assertTrue(ise.getMessage().contains("was called in stopped state"));
    }

    @Test
    void evaluate_whenScriptEvaluatorIsNull_throwsEvaluationException() throws Exception {
        // Nullify the script evaluator after start.
        evaluator.start();
        evaluator.setScriptEvaluator(null);
        EvaluationException ee = assertThrows(EvaluationException.class, () -> evaluator.evaluate("event"));
        // The underlying NPE is wrapped.
        assertTrue(ee.getCause() instanceof NullPointerException);
    }

    @Test
    void evaluate_whenScriptEvaluatorIsNull_reachesThreshold_stopsEvaluator() throws Exception {
        // Nullify the script evaluator after start.
        evaluator.start();
        evaluator.setScriptEvaluator(null);
        // Four consecutive calls should trigger stop().
        for (int i = 0; i < JaninoEventEvaluatorBase.ERROR_THRESHOLD; i++) {
            try {
                evaluator.evaluate("event");
            } catch (EvaluationException ignored) {
            }
        }
        assertFalse(evaluator.isStarted(), "Evaluator should be stopped after reaching error threshold with null ScriptEvaluator");
    }

    @Test
    void evaluate_whenScriptReturnsNull_throwsEvaluationException() throws Exception {
        // Arrange: script evaluator returns null (causes NPE on unboxing).
        when(scriptEvaluatorMock.evaluate(any(Object[].class))).thenReturn(null);
        evaluator.start();
        EvaluationException ee = assertThrows(EvaluationException.class, () -> evaluator.evaluate("event"));
        assertTrue(ee.getCause() instanceof NullPointerException);
    }

    @Test
    void evaluate_whenScriptReturnsNonBoolean_throwsEvaluationException() throws Exception {
        // Arrange: script evaluator returns an Integer (invalid cast).
        when(scriptEvaluatorMock.evaluate(any(Object[].class))).thenReturn(Integer.valueOf(42));
        evaluator.start();
        EvaluationException ee = assertThrows(EvaluationException.class, () -> evaluator.evaluate("event"));
        assertTrue(ee.getCause() instanceof ClassCastException);
    }

    @Test
    void evaluate_whenGetParameterValuesThrows_throwsEvaluationException() throws Exception {
        // Use the special subclass that throws from getParameterValues.
        ThrowingParameterEvaluator throwingEval = new ThrowingParameterEvaluator("true");
        throwingEval.setScriptEvaluator(scriptEvaluatorMock);
        throwingEval.start();
        EvaluationException ee = assertThrows(EvaluationException.class, () -> throwingEval.evaluate("event"));
        assertTrue(ee.getCause() instanceof RuntimeException);
        assertEquals("parameter extraction failed", ee.getCause().getMessage());
    }
}
