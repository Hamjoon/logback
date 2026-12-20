package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import jakarta.mail.internet.InternetAddress;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_checkEntryConditions_Test {

    private TestSMTPAppender appender;

    private Layout<Object> layoutMock;

    private EventEvaluator<Object> evaluatorMock;

    /**
     * Minimal concrete subclass required to instantiate the abstract class.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Spy the concrete appender so that we can verify calls to the protected addError method.
        appender = Mockito.spy(new TestSMTPAppender());
        // Mock collaborators.
        layoutMock = mock(Layout.class);
        evaluatorMock = mock(EventEvaluator.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy and mocks – not strictly required because a new instance is created per test.
        appender = null;
        layoutMock = null;
        evaluatorMock = null;
    }

    @Test
    @DisplayName("checkEntryConditions returns false when appender is not started")
    void whenNotStarted_thenReturnsFalseAndLogsError() {
        // appender.started defaults to false (inherited from AppenderBase)
        boolean result = appender.checkEntryConditions();
        assertFalse(result, "Expected false because the appender has not been started");
        verify(appender).addError(contains("non-started"));
    }

    @Test
    @DisplayName("checkEntryConditions returns false when EventEvaluator is missing")
    void whenEvaluatorMissing_thenReturnsFalseAndLogsError() {
        // Simulate a started appender with a layout but without an evaluator.
        // sets started = true
        appender.start();
        // layout is present
        appender.setLayout(layoutMock);
        boolean result = appender.checkEntryConditions();
        assertFalse(result, "Expected false because EventEvaluator is null");
        verify(appender).addError(contains("No EventEvaluator"));
    }

    @Test
    @DisplayName("checkEntryConditions returns false when Layout is missing")
    void whenLayoutMissing_thenReturnsFalseAndLogsError() {
        // Simulate a started appender with an evaluator but without a layout.
        // sets started = true
        appender.start();
        // evaluator is present
        appender.setEvaluator(evaluatorMock);
        boolean result = appender.checkEntryConditions();
        assertFalse(result, "Expected false because Layout is null");
        verify(appender).addError(contains("No layout"));
    }

    @Test
    @DisplayName("checkEntryConditions returns true when all required fields are set")
    void whenAllConditionsMet_thenReturnsTrue() {
        // Fully configured appender.
        // sets started = true
        appender.start();
        appender.setEvaluator(evaluatorMock);
        appender.setLayout(layoutMock);
        boolean result = appender.checkEntryConditions();
        assertTrue(result, "Expected true because all entry conditions are satisfied");
        // No error should have been logged.
        verify(appender, never()).addError(anyString());
    }

    @Test
    @DisplayName("Not started – name is null – error mentions null")
    void whenNotStarted_nameNull_errorMessageContainsNull() {
        // By default the name field is null; we keep it that way.
        boolean result = appender.checkEntryConditions();
        assertFalse(result);
        // The error string contains the literal "null" because getName() returns null.
        verify(appender).addError(contains("null"));
    }

    @Test
    @DisplayName("Not started – name set – error mentions the custom name")
    void whenNotStarted_nameSet_errorMessageContainsName() {
        appender.setName("myAppender");
        // started remains false
        boolean result = appender.checkEntryConditions();
        assertFalse(result);
        verify(appender).addError(contains("myAppender"));
    }

    @Test
    @DisplayName("Started – both evaluator and layout missing – evaluator error takes precedence")
    void whenStarted_bothMissing_evaluatorErrorFirst() {
        // sets started = true
        appender.start();
        appender.setName("testAppender");
        // Both evaluator and layout are left null.
        boolean result = appender.checkEntryConditions();
        assertFalse(result);
        // Verify that the evaluator‑related message is logged and layout message is NOT logged.
        verify(appender).addError(contains("No EventEvaluator"));
        verify(appender, never()).addError(contains("No layout"));
    }

    @Test
    @DisplayName("Started – evaluator present, layout present, name set – returns true")
    void whenStarted_allSet_nameSet_returnsTrue() {
        // sets started = true
        appender.start();
        appender.setName("customAppender");
        appender.setEvaluator(evaluatorMock);
        appender.setLayout(layoutMock);
        boolean result = appender.checkEntryConditions();
        assertTrue(result);
        verify(appender, never()).addError(anyString());
    }
}
