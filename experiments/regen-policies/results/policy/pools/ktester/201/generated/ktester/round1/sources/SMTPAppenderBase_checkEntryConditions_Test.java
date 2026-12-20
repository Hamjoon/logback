package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.util.ContentTypeUtil;
import jakarta.mail.internet.InternetAddress;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_checkEntryConditions_Test {

    private TestAppender appender;

    /**
     * A minimal concrete implementation of the abstract {@link SMTPAppenderBase}.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {

        private final List<String> errorMessages = new ArrayList<>();

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for test
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            return null;
        }

        /**
         * Capture error messages that the base class logs.
         */
        @Override
        public void addError(String msg) {
            // changed to public to match ContextAware contract
            errorMessages.add(msg);
            super.addError(msg);
        }

        List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        appender.setName("testAppender");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        appender.stop();
    }

    /**
     * Utility to force the protected {@code started} flag to a desired value.
     */
    private static void setStartedFlag(AppenderBase<?> appender, boolean value) {
        try {
            Field startedField = AppenderBase.class.getDeclaredField("started");
            startedField.setAccessible(true);
            startedField.set(appender, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void whenAppenderNotStarted_checkEntryConditionsReturnsFalseAndLogsError() {
        // Appender is left in the default not‑started state.
        boolean result = appender.checkEntryConditions();
        assertFalse(result, "checkEntryConditions should return false when appender is not started");
        assertFalse(appender.getErrorMessages().isEmpty(), "An error message should be recorded");
        assertTrue(appender.getErrorMessages().get(0).contains("non-started appender"), "Error should mention non‑started appender");
    }

    @Test
    void whenEventEvaluatorMissing_checkEntryConditionsReturnsFalseAndLogsError() {
        // Prepare a started appender with a layout but without an EventEvaluator.
        setStartedFlag(appender, true);
        @SuppressWarnings("unchecked")
        LayoutBase<Object> layout = mock(LayoutBase.class);
        // layout is present
        appender.setLayout(layout);
        // eventEvaluator stays null
        boolean result = appender.checkEntryConditions();
        assertFalse(result, "checkEntryConditions should return false when EventEvaluator is null");
        assertFalse(appender.getErrorMessages().isEmpty(), "An error message should be recorded");
        assertTrue(appender.getErrorMessages().get(0).contains("No EventEvaluator"), "Error should mention missing EventEvaluator");
    }

    @Test
    void whenLayoutMissing_checkEntryConditionsReturnsFalseAndLogsError() {
        // Prepare a started appender with an EventEvaluator but without a layout.
        setStartedFlag(appender, true);
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = mock(EventEvaluator.class);
        appender.setEvaluator(evaluator);
        // layout stays null
        boolean result = appender.checkEntryConditions();
        assertFalse(result, "checkEntryConditions should return false when layout is null");
        assertFalse(appender.getErrorMessages().isEmpty(), "An error message should be recorded");
        assertTrue(appender.getErrorMessages().get(0).contains("No layout set"), "Error should mention missing layout");
    }

    @Test
    void whenAllPrerequisitesMet_checkEntryConditionsReturnsTrue() {
        // Provide both a layout and an EventEvaluator and mark the appender as started.
        setStartedFlag(appender, true);
        @SuppressWarnings("unchecked")
        LayoutBase<Object> layout = mock(LayoutBase.class);
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = mock(EventEvaluator.class);
        appender.setLayout(layout);
        appender.setEvaluator(evaluator);
        boolean result = appender.checkEntryConditions();
        assertTrue(result, "checkEntryConditions should return true when all conditions are satisfied");
        assertTrue(appender.getErrorMessages().isEmpty(), "No error messages should be recorded when conditions are met");
    }

    @Test
    void earlyExitWhenNotStarted_evaluatorSetLayoutNull() {
        // Appender not started, evaluator is set, layout remains null.
        EventEvaluator<Object> evaluator = mock(EventEvaluator.class);
        appender.setEvaluator(evaluator);
        // started flag stays false
        boolean result = appender.checkEntryConditions();
        assertFalse(result, "Should return false because appender is not started");
        assertEquals(1, appender.getErrorMessages().size(), "Exactly one error message should be logged");
        assertTrue(appender.getErrorMessages().get(0).contains("non-started appender"), "Error must mention the non‑started state, not evaluator/layout issues");
    }

    @Test
    void earlyExitWhenNotStarted_layoutSetEvaluatorNull() {
        // Appender not started, layout is set, evaluator stays null.
        LayoutBase<Object> layout = mock(LayoutBase.class);
        appender.setLayout(layout);
        // started flag stays false
        boolean result = appender.checkEntryConditions();
        assertFalse(result, "Should return false because appender is not started");
        assertEquals(1, appender.getErrorMessages().size(), "Exactly one error message should be logged");
        assertTrue(appender.getErrorMessages().get(0).contains("non-started appender"), "Error must mention the non‑started state, not evaluator/layout issues");
    }

    @Test
    void bothEvaluatorAndLayoutMissingWhenStarted_reportsEvaluatorFirst() {
        // Appender started, both evaluator and layout are null.
        setStartedFlag(appender, true);
        // No evaluator, no layout
        boolean result = appender.checkEntryConditions();
        assertFalse(result, "Should return false because evaluator is missing");
        assertEquals(1, appender.getErrorMessages().size(), "Only one error message should be logged");
        assertTrue(appender.getErrorMessages().get(0).contains("No EventEvaluator"), "Error must mention missing EventEvaluator and not layout");
    }

    @Test
    void repeatedSuccessfulChecks_consistentResultAndNoSideEffects() {
        // Properly initialise the appender once.
        setStartedFlag(appender, true);
        LayoutBase<Object> layout = mock(LayoutBase.class);
        EventEvaluator<Object> evaluator = mock(EventEvaluator.class);
        appender.setLayout(layout);
        appender.setEvaluator(evaluator);
        // First call – baseline.
        boolean first = appender.checkEntryConditions();
        assertTrue(first, "First call should succeed");
        assertTrue(appender.getErrorMessages().isEmpty(), "No errors should be recorded after first successful check");
        // Second call – should behave identically.
        boolean second = appender.checkEntryConditions();
        assertTrue(second, "Second call should also succeed");
        assertTrue(appender.getErrorMessages().isEmpty(), "No errors should be recorded after repeated successful checks");
    }
}
