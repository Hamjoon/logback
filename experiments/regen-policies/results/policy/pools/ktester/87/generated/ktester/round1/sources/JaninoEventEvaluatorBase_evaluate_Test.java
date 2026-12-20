package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.codehaus.janino.ScriptEvaluator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class JaninoEventEvaluatorBase_evaluate_Test {

    /**
     * Concrete evaluator used for the tests.
     */
    private TestEvaluator evaluator;

    /**
     * Mocked ScriptEvaluator that the concrete evaluator will delegate to.
     */
    @Mock
    private ScriptEvaluator scriptEvaluatorMock;

    /**
     * Simple event object – the concrete type of the generic parameter is irrelevant for the tests.
     */
    private static final Object DUMMY_EVENT = new Object();

    /**
     * Minimal concrete implementation of {@link JaninoEventEvaluatorBase} for testing.
     */
    private static class TestEvaluator extends JaninoEventEvaluatorBase<Object> {

        /* --------------------------------------------------------------- *
         *  Boiler‑plate implementations – the tests do not depend on them *
         * --------------------------------------------------------------- */
        @Override
        protected String getDecoratedExpression() {
            // No decoration needed for the test
            return getExpression();
        }

        @Override
        public String getExpression() {
            // The expression itself is irrelevant because we bypass compilation.
            return "";
        }

        @Override
        public List<Matcher> getMatcherList() {
            return matcherList;
        }

        @Override
        protected String[] getParameterNames() {
            return new String[0];
        }

        @Override
        protected Class<?>[] getParameterTypes() {
            return new Class[0];
        }

        @Override
        protected Object[] getParameterValues(Object event) {
            return new Object[0];
        }

        @Override
        public void setExpression(String expression) {
            // No‑op – the concrete class does not store the expression for this test.
        }

        /**
         * Starts the evaluator without invoking the parent {@code JaninoEventEvaluatorBase.start()}
         * (which would compile a script and replace the mocked {@link ScriptEvaluator}).
         * The method simply flips the protected {@code started} flag defined in
         * {@link EventEvaluatorBase} via reflection.
         */
        @Override
        public void start() {
            setStartedFlag(true);
        }

        /**
         * Stops the evaluator by clearing the protected {@code started} flag.
         */
        @Override
        public void stop() {
            setStartedFlag(false);
        }

        /**
         * Exposes the protected {@code isStarted()} method from {@link EventEvaluatorBase}
         * so that the test can verify the started/stopped state.
         */
        @Override
        public boolean isStarted() {
            return super.isStarted();
        }

        /**
         * Helper that toggles the {@code started} field in {@link EventEvaluatorBase}.
         */
        private void setStartedFlag(boolean value) {
            try {
                Field f = EventEvaluatorBase.class.getDeclaredField("started");
                f.setAccessible(true);
                f.setBoolean(this, value);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        evaluator = new TestEvaluator();
        // inject the mocked ScriptEvaluator (package‑private field)
        evaluator.scriptEvaluator = scriptEvaluatorMock;
    }

    @AfterEach
    void teardownAfterEach() {
        clearInvocations(scriptEvaluatorMock);
    }

    /* --------------------------------------------------------------------- *
     *  Helper to read the private errorCount field via reflection.
     * --------------------------------------------------------------------- */
    private int getPrivateErrorCount(JaninoEventEvaluatorBase<?> eval) {
        try {
            Field f = JaninoEventEvaluatorBase.class.getDeclaredField("errorCount");
            f.setAccessible(true);
            return f.getInt(eval);
        } catch (ReflectiveOperationException e) {
            fail("Unable to access errorCount field via reflection", e);
            // unreachable
            return -1;
        }
    }

    /**
     * Verifies that calling {@code evaluate} while the evaluator is not started
     * results in an {@link IllegalStateException}.
     */
    @Test
    void evaluate_whenNotStarted_throwsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> evaluator.evaluate(DUMMY_EVENT));
        assertTrue(ex.getMessage().contains("was called in stopped state"));
    }

    /**
     * Verifies that a successful script evaluation returning {@code true}
     * is propagated by {@code evaluate}.
     */
    @Test
    void evaluate_whenScriptReturnsTrue_returnsTrue() throws Exception {
        evaluator.start();
        when(scriptEvaluatorMock.evaluate(any(Object[].class))).thenReturn(Boolean.TRUE);
        assertTrue(evaluator.evaluate(DUMMY_EVENT));
        verify(scriptEvaluatorMock, times(1)).evaluate(any(Object[].class));
    }

    /**
     * Verifies that a successful script evaluation returning {@code false}
     * is propagated by {@code evaluate}.
     */
    @Test
    void evaluate_whenScriptReturnsFalse_returnsFalse() throws Exception {
        evaluator.start();
        when(scriptEvaluatorMock.evaluate(any(Object[].class))).thenReturn(Boolean.FALSE);
        assertFalse(evaluator.evaluate(DUMMY_EVENT));
        verify(scriptEvaluatorMock, times(1)).evaluate(any(Object[].class));
    }

    /**
     * Verifies that when the underlying {@link ScriptEvaluator} throws an
     * exception, the evaluator increments its error counter and eventually
     * stops after reaching the {@code ERROR_THRESHOLD}.
     */
    @Test
    void evaluate_whenScriptThrowsException_stopsAfterThreshold() throws Exception {
        evaluator.start();
        when(scriptEvaluatorMock.evaluate(any(Object[].class))).thenThrow(new RuntimeException("script failure"));
        for (int i = 1; i <= 3; i++) {
            EvaluationException ee = assertThrows(EvaluationException.class, () -> evaluator.evaluate(DUMMY_EVENT));
            assertTrue(ee.getMessage().contains("caused an exception"));
            assertTrue(evaluator.isStarted(), "Evaluator should still be started after " + i + " failure(s)");
        }
        EvaluationException fourth = assertThrows(EvaluationException.class, () -> evaluator.evaluate(DUMMY_EVENT));
        assertTrue(fourth.getMessage().contains("caused an exception"));
        assertFalse(evaluator.isStarted(), "Evaluator should be stopped after reaching the error threshold");
        IllegalStateException afterStop = assertThrows(IllegalStateException.class, () -> evaluator.evaluate(DUMMY_EVENT));
        assertTrue(afterStop.getMessage().contains("was called in stopped state"));
    }

    @ParameterizedTest(name = "evaluate() returns {0}")
    @ValueSource(booleans = { true, false })
    @DisplayName("evaluate() propagates ScriptEvaluator boolean result")
    void evaluate_whenScriptReturnsBoolean_propagatesResult(boolean scriptResult) throws Exception {
        evaluator.start();
        when(scriptEvaluatorMock.evaluate(any(Object[].class))).thenReturn(scriptResult ? Boolean.TRUE : Boolean.FALSE);
        assertEquals(scriptResult, evaluator.evaluate(DUMMY_EVENT));
        verify(scriptEvaluatorMock, times(1)).evaluate(any(Object[].class));
    }

    @Test
    @DisplayName("evaluate() re‑throws EvaluationException and keeps evaluator started when failures < threshold")
    void evaluate_whenScriptThrowsException_belowThreshold_keepsStarted() throws Exception {
        evaluator.start();
        when(scriptEvaluatorMock.evaluate(any(Object[].class))).thenThrow(new RuntimeException("script failure"));
        for (int i = 1; i <= 3; i++) {
            EvaluationException ee = assertThrows(EvaluationException.class, () -> evaluator.evaluate(DUMMY_EVENT), "Expected EvaluationException on call " + i);
            assertTrue(ee.getMessage().contains("caused an exception"));
            assertTrue(evaluator.isStarted(), "Evaluator should still be started after " + i + " failure(s)");
            int errorCount = getPrivateErrorCount(evaluator);
            assertEquals(i, errorCount, "errorCount should be " + i + " after " + i + " failures");
        }
    }

    @Test
    @DisplayName("evaluate() stops evaluator after reaching ERROR_THRESHOLD")
    void evaluate_whenScriptThrowsException_reachesThreshold_stopsEvaluator() throws Exception {
        evaluator.start();
        when(scriptEvaluatorMock.evaluate(any(Object[].class))).thenThrow(new RuntimeException("script failure"));
        for (int i = 1; i <= 3; i++) {
            EvaluationException ee = assertThrows(EvaluationException.class, () -> evaluator.evaluate(DUMMY_EVENT));
            assertTrue(ee.getMessage().contains("caused an exception"));
            assertTrue(evaluator.isStarted(), "Evaluator should still be started after " + i + " failure(s)");
        }
        EvaluationException fourth = assertThrows(EvaluationException.class, () -> evaluator.evaluate(DUMMY_EVENT));
        assertTrue(fourth.getMessage().contains("caused an exception"));
        assertFalse(evaluator.isStarted(), "Evaluator must be stopped after reaching the error threshold");
        int finalErrorCount = getPrivateErrorCount(evaluator);
        assertEquals(JaninoEventEvaluatorBase.ERROR_THRESHOLD, finalErrorCount, "errorCount should equal the ERROR_THRESHOLD after the fourth failure");
        IllegalStateException afterStop = assertThrows(IllegalStateException.class, () -> evaluator.evaluate(DUMMY_EVENT));
        assertTrue(afterStop.getMessage().contains("was called in stopped state"));
    }
}
