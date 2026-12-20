package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SMTPAppenderBase_checkEntryConditions_3_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that records
     * error messages added via {@code addError(String)} so that the test can
     * assert on them.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        private final List<String> errorMessages = new ArrayList<>();

        /** expose a way to manipulate the protected {@code started} flag */
        void setStarted(boolean started) {
            this.started = started;
        }

        /** expose the stored error messages */
        List<String> getErrorMessages() {
            return errorMessages;
        }

        /** clear previously stored errors */
        void clearErrors() {
            errorMessages.clear();
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for the test
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // no‑op for the test
        }

        @Override
        protected String makeSubject(CyclicBuffer<Object> cb) {
            return "test-subject";
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb) {
            // no‑op for the test
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // a simple mock Layout is sufficient for the test
            Layout<Object> layout = Mockito.mock(Layout.class);
            Mockito.when(layout.doLayout(Mockito.any())).thenReturn("");
            return layout;
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
            super.addError(msg);
        }
    }

    @Test
    public void testCheckEntryConditions() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setName("TEST");

        /* -------------------------------------------------
         * 1. Appender not started
         * ------------------------------------------------- */
        assertFalse("checkEntryConditions should fail when not started",
                appender.checkEntryConditions());
        assertThat("Error about non‑started appender expected",
                appender.getErrorMessages(),
                hasItem(containsString("non-started appender")));

        /* -------------------------------------------------
         * 2. Started, but EventEvaluator is missing
         * ------------------------------------------------- */
        appender.setStarted(true);
        appender.setLayout(Mockito.mock(Layout.class));
        appender.setEvaluator(null);
        appender.clearErrors();

        assertFalse("checkEntryConditions should fail when EventEvaluator is null",
                appender.checkEntryConditions());
        assertThat("Error about missing EventEvaluator expected",
                appender.getErrorMessages(),
                hasItem(containsString("No EventEvaluator")));

        /* -------------------------------------------------
         * 3. Started, EventEvaluator present, but Layout is missing
         * ------------------------------------------------- */
        appender.setEvaluator(Mockito.mock(EventEvaluator.class));
        appender.setLayout(null);
        appender.clearErrors();

        assertFalse("checkEntryConditions should fail when Layout is null",
                appender.checkEntryConditions());
        assertThat("Error about missing Layout expected",
                appender.getErrorMessages(),
                hasItem(containsString("No layout")));

        /* -------------------------------------------------
         * 4. All required fields are set – should succeed
         * ------------------------------------------------- */
        appender.setLayout(Mockito.mock(Layout.class));
        appender.clearErrors();

        assertTrue("checkEntryConditions should succeed when all conditions are met",
                appender.checkEntryConditions());
        assertTrue("No error messages should be recorded on success",
                appender.getErrorMessages().isEmpty());
    }
}
