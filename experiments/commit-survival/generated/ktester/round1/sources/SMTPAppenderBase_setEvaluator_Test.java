package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import ch.qos.logback.core.boolex.EvaluationException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setEvaluator_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete test implementation of the abstract class.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        /**
         * Expose the protected {@code eventEvaluator} for verification.
         */
        EventEvaluator<String> getEventEvaluator() {
            return this.eventEvaluator;
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op for testing
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // dummy – not used in these tests
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // dummy – not used in these tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op for testing
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        // The parent class expects start/stop lifecycle handling; we keep it simple.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
        }
    }

    // Example of how a parameterized test could be added later:
    static Stream<EventEvaluator<String>> evaluatorProvider() {
        return Stream.of(mock(EventEvaluator.class), null);
    }

    @Test
    void setEvaluator_assignsGivenEvaluator(@Mock EventEvaluator<String> mockEvaluator) {
        appender.setEvaluator(mockEvaluator);
        assertSame(mockEvaluator, appender.getEventEvaluator(), "The evaluator set via setEvaluator should be stored internally.");
    }

    @Test
    void setEvaluator_allowsNullEvaluator() {
        EventEvaluator<String> first = mock(EventEvaluator.class);
        appender.setEvaluator(first);
        assertSame(first, appender.getEventEvaluator(), "Pre‑condition: evaluator should be set.");
        appender.setEvaluator(null);
        assertNull(appender.getEventEvaluator(), "Setting a null evaluator should clear the internal reference.");
    }

    @Test
    void setEvaluator_overwritesPreviousEvaluator(@Mock EventEvaluator<String> first, @Mock EventEvaluator<String> second) {
        appender.setEvaluator(first);
        assertSame(first, appender.getEventEvaluator());
        appender.setEvaluator(second);
        assertSame(second, appender.getEventEvaluator(), "A subsequent call to setEvaluator must overwrite the previous reference.");
    }

    @Test
    void setEvaluator_beforeStart(@Mock EventEvaluator<String> evaluator) {
        TestSMTPAppender fresh = new TestSMTPAppender();
        fresh.setEvaluator(evaluator);
        assertSame(evaluator, fresh.getEventEvaluator(), "Evaluator set before start() should be retained.");
        assertDoesNotThrow(fresh::start, "Calling start() after setEvaluator must not throw.");
        fresh.stop();
    }

    @Test
    void setEvaluator_afterStart(@Mock EventEvaluator<String> evaluator) {
        assertTrue(appender.isStarted(), "Pre‑condition: appender must be started.");
        appender.setEvaluator(evaluator);
        assertSame(evaluator, appender.getEventEvaluator(), "Evaluator set after start() should replace the previous reference.");
    }

    @Test
    void setEvaluator_afterStop(@Mock EventEvaluator<String> evaluator) {
        appender.stop();
        assertFalse(appender.isStarted(), "Pre‑condition: appender must be stopped.");
        appender.setEvaluator(evaluator);
        assertSame(evaluator, appender.getEventEvaluator(), "Evaluator set after stop() should be stored without error.");
    }

    @Test
    void setEvaluator_withEvaluatorThrowingEvaluationException() throws EvaluationException {
        // Create a mock that would throw EvaluationException if evaluate() were called.
        @SuppressWarnings("unchecked")
        EventEvaluator<String> throwingEval = mock(EventEvaluator.class);
        // No stubbing – we only verify that setEvaluator does NOT invoke evaluate().
        assertDoesNotThrow(() -> appender.setEvaluator(throwingEval), "setEvaluator must not call evaluate() and thus must not propagate EvaluationException.");
        assertSame(throwingEval, appender.getEventEvaluator(), "The throwing evaluator should be stored even though its evaluate() throws.");
        verifyNoInteractions(throwingEval);
    }

    @Test
    void setEvaluator_withEvaluatorThrowingRuntimeException() throws Exception {
        // Create a mock that would throw RuntimeException if evaluate() were called.
        @SuppressWarnings("unchecked")
        EventEvaluator<String> runtimeEval = mock(EventEvaluator.class);
        // No stubbing – we just ensure setEvaluator does not trigger the exception.
        assertDoesNotThrow(() -> appender.setEvaluator(runtimeEval), "setEvaluator must not invoke evaluate() and therefore must not propagate RuntimeException.");
        assertSame(runtimeEval, appender.getEventEvaluator(), "Runtime‑exception‑throwing evaluator should be stored unchanged.");
        verifyNoInteractions(runtimeEval);
    }

    @Test
    void setEvaluator_idempotentSameInstance(@Mock EventEvaluator<String> evaluator) {
        appender.setEvaluator(evaluator);
        assertSame(evaluator, appender.getEventEvaluator());
        appender.setEvaluator(evaluator);
        assertSame(evaluator, appender.getEventEvaluator(), "Setting the same evaluator instance twice must keep the same reference.");
    }

    @Test
    void setEvaluator_sequenceClearAndReplace(@Mock EventEvaluator<String> evalB, @Mock EventEvaluator<String> evalC) {
        appender.setEvaluator(evalB);
        assertSame(evalB, appender.getEventEvaluator());
        appender.setEvaluator(null);
        assertNull(appender.getEventEvaluator(), "Evaluator should be null after setting null.");
        appender.setEvaluator(evalC);
        assertSame(evalC, appender.getEventEvaluator(), "Final evaluator reference must be the last non‑null instance.");
    }

    @Test
    void setEvaluator_acceptsDynamicProxy() {
        InvocationHandler handler = (proxy, method, args) -> {
            if ("evaluate".equals(method.getName())) {
                // always true
                return true;
            }
            // default behaviour for Object methods
            return method.invoke(this, args);
        };
        @SuppressWarnings("unchecked")
        EventEvaluator<String> proxyEval = (EventEvaluator<String>) Proxy.newProxyInstance(EventEvaluator.class.getClassLoader(), new Class<?>[] { EventEvaluator.class }, handler);
        assertDoesNotThrow(() -> appender.setEvaluator(proxyEval), "Dynamic proxy implementing EventEvaluator must be accepted.");
        assertSame(proxyEval, appender.getEventEvaluator(), "The proxy instance should be stored as the evaluator.");
    }

    @ParameterizedTest
    @MethodSource("evaluatorProvider")
    void setEvaluator_parameterized(EventEvaluator<String> evaluator) {
        assertDoesNotThrow(() -> appender.setEvaluator(evaluator));
        assertEquals(evaluator, appender.getEventEvaluator(), "Stored evaluator must match the supplied instance.");
    }
}
