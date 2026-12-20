package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SMTPAppenderBase_checkEntryConditions_3_SBTest {

    /**
     * Concrete subclass of {@link SMTPAppenderBase} that exposes the
     * {@code started} flag and captures the last error message passed to
     * {@code addError(String)}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        private String lastError;

        /** expose the protected {@code started} flag */
        void setStartedFlag(boolean started) {
            this.started = started;
        }

        String getLastError() {
            return lastError;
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
        protected void addError(String msg) {
            this.lastError = msg;
            super.addError(msg);
        }
    }

    @Test
    public void testCheckEntryConditions() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setName("testAppender");

        /* -------------------------------------------------
         * 1. Appender not started
         * ------------------------------------------------- */
        appender.setStartedFlag(false);
        assertFalse("checkEntryConditions should fail when not started", appender.checkEntryConditions());
        assertThat("Error message should mention non‑started appender",
                appender.getLastError(), Matchers.containsString("non-started"));

        /* -------------------------------------------------
         * 2. Started but EventEvaluator is missing
         * ------------------------------------------------- */
        appender.setStartedFlag(true);
        appender.setEventEvaluator(null);
        // supply a non‑null layout (any Layout implementation works)
        appender.setLayout(new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return "";
            }

            @Override
            public void start() {
                // no‑op
            }
        });
        assertFalse("checkEntryConditions should fail when EventEvaluator is null", appender.checkEntryConditions());
        assertThat("Error message should mention missing EventEvaluator",
                appender.getLastError(), Matchers.containsString("No EventEvaluator"));

        /* -------------------------------------------------
         * 3. Started with EventEvaluator but Layout is missing
         * ------------------------------------------------- */
        appender.setEventEvaluator(Mockito.mock(EventEvaluator.class));
        appender.setLayout(null);
        assertFalse("checkEntryConditions should fail when Layout is null", appender.checkEntryConditions());
        assertThat("Error message should mention missing layout",
                appender.getLastError(), Matchers.containsString("No layout"));

        /* -------------------------------------------------
         * 4. All required components are present – should succeed
         * ------------------------------------------------- */
        appender.setLayout(new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return "";
            }

            @Override
            public void start() {
                // no‑op
            }
        });
        // reset captured error before the final check
        appender.lastError = null;
        assertTrue("checkEntryConditions should succeed when all conditions are met", appender.checkEntryConditions());
        assertNull("No error should be recorded when conditions are satisfied", appender.getLastError());
    }
}
