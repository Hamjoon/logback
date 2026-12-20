package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_checkEntryConditions_3_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * invoke {@code checkEntryConditions()} without dealing with the abstract
     * networking logic.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        private final List<String> errors = new ArrayList<>();

        @Override
        protected void fillBuffer(Object eventObject) {
            // no‑op for testing
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // no‑op for testing
        }

        @Override
        protected String makeSubject(Object eventObject) {
            return "test-subject";
        }

        /**
         * {@link SMTPAppenderBase} requires a concrete implementation of this
         * method. For the purpose of the test we simply return a very small
         * {@link Layout} implementation that formats the event using its
         * {@code toString()} representation.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return new Layout<Object>() {
                @Override
                public String doLayout(Object event) {
                    return event == null ? "" : event.toString();
                }

                @Override
                public void start() {
                    // no‑op
                }

                @Override
                public void stop() {
                    // no‑op
                }

                @Override
                public boolean isStarted() {
                    return true;
                }

                @Override
                public void setContext(ch.qos.logback.core.Context context) {
                    // no‑op
                }

                @Override
                public ch.qos.logback.core.Context getContext() {
                    return null;
                }

                @Override
                public void addStatus(ch.qos.logback.core.status.Status status) {
                    // no‑op
                }

                @Override
                public void addInfo(String msg) {
                    // no‑op
                }

                @Override
                public void addInfo(String msg, Throwable ex) {
                    // no‑op
                }

                @Override
                public void addWarn(String msg) {
                    // no‑op
                }

                @Override
                public void addWarn(String msg, Throwable ex) {
                    // no‑op
                }

                @Override
                public void addError(String msg) {
                    // no‑op
                }

                @Override
                public void addError(String msg, Throwable ex) {
                    // no‑op
                }
            };
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
            super.addError(msg);
        }

        List<String> getErrors() {
            return errors;
        }

        void clearErrors() {
            errors.clear();
        }
    }

    /**
     * Utility to force the {@code started} flag of an {@link AppenderBase}
     * instance to {@code true} without invoking the real {@code start()} logic.
     */
    private static void forceStarted(AppenderBase<?> appender) throws Exception {
        Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.setBoolean(appender, true);
    }

    @Test
    public void testCheckEntryConditions() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setName("TEST-APPENDER");

        // -----------------------------------------------------------------
        // Scenario 1: appender not started
        // -----------------------------------------------------------------
        appender.clearErrors();
        // provide required collaborators so that the failure is only due to
        // the started flag
        appender.setEventEvaluator(Mockito.mock(EventEvaluator.class));
        appender.setLayout(Mockito.mock(Layout.class));
        // do NOT start the appender
        assertFalse("checkEntryConditions should return false when not started",
                appender.checkEntryConditions());
        assertTrue("Error message about non‑started appender expected",
                appender.getErrors().stream()
                        .anyMatch(m -> m.contains("Attempting to append to a non-started appender")));

        // -----------------------------------------------------------------
        // Scenario 2: started but no EventEvaluator
        // -----------------------------------------------------------------
        appender.clearErrors();
        forceStarted(appender);
        appender.setEventEvaluator(null);      // explicitly null
        appender.setLayout(Mockito.mock(Layout.class));
        assertFalse("checkEntryConditions should return false when EventEvaluator is null",
                appender.checkEntryConditions());
        assertTrue("Error message about missing EventEvaluator expected",
                appender.getErrors().stream()
                        .anyMatch(m -> m.contains("No EventEvaluator is set")));

        // -----------------------------------------------------------------
        // Scenario 3: started, EventEvaluator present, but no Layout
        // -----------------------------------------------------------------
        appender.clearErrors();
        forceStarted(appender);
        appender.setEventEvaluator(Mockito.mock(EventEvaluator.class));
        appender.setLayout(null);              // explicitly null
        assertFalse("checkEntryConditions should return false when Layout is null",
                appender.checkEntryConditions());
        assertTrue("Error message about missing Layout expected",
                appender.getErrors().stream()
                        .anyMatch(m -> m.contains("No layout set")));

        // -----------------------------------------------------------------
        // Scenario 4: all required fields are set and appender is started
        // -----------------------------------------------------------------
        appender.clearErrors();
        forceStarted(appender);
        appender.setEventEvaluator(Mockito.mock(EventEvaluator.class));
        appender.setLayout(Mockito.mock(Layout.class));
        assertTrue("checkEntryConditions should return true when all conditions are satisfied",
                appender.checkEntryConditions());
        assertTrue("No new error messages should be recorded when conditions are satisfied",
                appender.getErrors().isEmpty());
    }
}
