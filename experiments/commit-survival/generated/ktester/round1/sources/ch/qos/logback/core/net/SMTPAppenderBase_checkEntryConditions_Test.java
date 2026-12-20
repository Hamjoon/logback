package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_checkEntryConditions_Test {

    private TestSMTPAppender appender;

    private Layout<Object> mockLayout;

    private EventEvaluator<Object> mockEvaluator;

    /**
     * Minimal concrete subclass needed to instantiate the abstract class.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        /**
         * Allows the test to manipulate the protected {@code started} flag.
         */
        void setStartedFlag(boolean started) {
            this.started = started;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for tests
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
            // no‑op for tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        mockLayout = mock(Layout.class);
        mockEvaluator = mock(EventEvaluator.class);
        // Use a Mockito spy so we can verify calls to the protected addError method
        appender = Mockito.spy(new TestSMTPAppender());
        // give the appender a name to make error messages deterministic
        appender.setName("TEST");
    }

    @Test
    void whenAppenderNotStarted_thenCheckEntryConditionsReturnsFalseAndLogsError() {
        // Appender is deliberately left not started
        appender.setStartedFlag(false);
        boolean result = appender.checkEntryConditions();
        assertFalse(result);
        verify(appender).addError(contains("non-started"));
    }

    @Test
    void whenEvaluatorIsNull_thenCheckEntryConditionsReturnsFalseAndLogsError() {
        appender.setStartedFlag(true);
        // layout is present
        appender.setLayout(mockLayout);
        // evaluator deliberately left null
        boolean result = appender.checkEntryConditions();
        assertFalse(result);
        verify(appender).addError(contains("No EventEvaluator"));
    }

    @Test
    void whenLayoutIsNull_thenCheckEntryConditionsReturnsFalseAndLogsError() {
        appender.setStartedFlag(true);
        // evaluator is present
        appender.setEvaluator(mockEvaluator);
        // layout deliberately left null
        boolean result = appender.checkEntryConditions();
        assertFalse(result);
        verify(appender).addError(contains("No layout"));
    }

    @Test
    void whenAllPrerequisitesMet_thenCheckEntryConditionsReturnsTrue() {
        appender.setStartedFlag(true);
        appender.setEvaluator(mockEvaluator);
        appender.setLayout(mockLayout);
        boolean result = appender.checkEntryConditions();
        assertTrue(result);
        // No error should be logged
        verify(appender, never()).addError(anyString());
    }

    @Test
    void whenStoppedAfterBeingStarted_thenCheckEntryConditionsReturnsFalseAndLogsError() {
        // Prepare a correctly configured, started appender.
        appender.setStartedFlag(true);
        appender.setEvaluator(mockEvaluator);
        appender.setLayout(mockLayout);
        // Simulate a stop – the synchronized stop() method clears the started flag.
        appender.stop();
        boolean result = appender.checkEntryConditions();
        assertFalse(result);
        verify(appender).addError(contains("non-started"));
    }

    @Test
    void whenLayoutBecomesNullAfterStart_thenCheckEntryConditionsReturnsFalseAndLogsError() {
        appender.setStartedFlag(true);
        appender.setEvaluator(mockEvaluator);
        appender.setLayout(mockLayout);
        // Explicitly clear the layout after the appender is considered started.
        appender.setLayout(null);
        boolean result = appender.checkEntryConditions();
        assertFalse(result);
        verify(appender).addError(contains("No layout"));
    }

    @Test
    void whenEvaluatorBecomesNullAfterStart_thenCheckEntryConditionsReturnsFalseAndLogsError() {
        appender.setStartedFlag(true);
        appender.setEvaluator(mockEvaluator);
        appender.setLayout(mockLayout);
        // Clear the evaluator after the appender is started.
        appender.setEvaluator(null);
        boolean result = appender.checkEntryConditions();
        assertFalse(result);
        verify(appender).addError(contains("No EventEvaluator"));
    }

    @Test
    void whenBothEvaluatorAndLayoutAreNullWhileStarted_thenCheckEntryConditionsFailsOnEvaluatorFirst() {
        appender.setStartedFlag(true);
        // Both evaluator and layout remain null.
        boolean result = appender.checkEntryConditions();
        assertFalse(result);
        // The method checks the evaluator first, so the error should mention it.
        verify(appender).addError(contains("No EventEvaluator"));
        verify(appender, never()).addError(contains("No layout"));
    }

    @ParameterizedTest(name = "asynchronousSending={0} => checkEntryConditions returns true")
    @CsvSource({ "true", "false" })
    void whenAsyncFlagIrrelevant_thenCheckEntryConditionsReturnsTrue(boolean asyncFlag) {
        appender.setStartedFlag(true);
        appender.setEvaluator(mockEvaluator);
        appender.setLayout(mockLayout);
        // explicitly set for clarity
        appender.setAsynchronousSending(asyncFlag);
        boolean result = appender.checkEntryConditions();
        assertTrue(result);
        verify(appender, never()).addError(anyString());
    }
}