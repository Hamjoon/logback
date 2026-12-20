package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#checkEntryConditions()}.
 */
public class SMTPAppenderBase_checkEntryConditions_3_SBDTest {

    /**
     * A minimal concrete subclass of {@link SMTPAppenderBase} that records the last
     * error message passed to {@code addError}.  The {@code startInternal} and
     * {@code stopInternal} methods are overridden to avoid any side‑effects.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        /* package‑private so the test can reset it directly */
        String lastError;

        @Override
        protected void startInternal() {
            // no‑op for testing
        }

        @Override
        protected void stopInternal() {
            // no‑op for testing
        }

        @Override
        public void addError(String msg) {
            this.lastError = msg;
            super.addError(msg);
        }

        String getLastError() {
            return lastError;
        }

        /**
         * {@link SMTPAppenderBase} requires subclasses to provide a concrete
         * implementation of this factory method.  For the purpose of the test we
         * can return a very simple {@link Layout} implementation that does nothing.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return new Layout<Object>() {
                @Override
                public String doLayout(Object event) {
                    return "";
                }

                @Override
                public void start() {
                }

                @Override
                public void stop() {
                }

                @Override
                public boolean isStarted() {
                    return true;
                }

                @Override
                public String getContentType() {
                    return "text/plain";
                }
            };
        }
    }

    @Test
    public void testCheckEntryConditions() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setName("TEST");

        // --------------------------------------------------------------------
        // 1. Not started – should fail and report non‑started error.
        // --------------------------------------------------------------------
        // (do not call start())
        appender.setEvaluator(Mockito.mock(EventEvaluator.class));
        appender.setLayout(Mockito.mock(Layout.class));
        assertFalse("Appender not started – checkEntryConditions should return false",
                appender.checkEntryConditions());
        assertNotNull("Error message should be recorded", appender.getLastError());
        assertTrue("Error should mention non‑started appender",
                appender.getLastError().contains("non-started appender"));

        // --------------------------------------------------------------------
        // 2. Started but no EventEvaluator – should fail and report missing evaluator.
        // --------------------------------------------------------------------
        appender.start(); // sets started = true
        appender.setEvaluator(null); // remove evaluator
        appender.setLayout(Mockito.mock(Layout.class)); // layout present
        appender.lastError = null; // reset captured error
        assertFalse("Missing EventEvaluator – checkEntryConditions should return false",
                appender.checkEntryConditions());
        assertNotNull(appender.getLastError());
        assertTrue(appender.getLastError().contains("No EventEvaluator"));

        // --------------------------------------------------------------------
        // 3. Started with evaluator but no layout – should fail and report missing layout.
        // --------------------------------------------------------------------
        appender.setEvaluator(Mockito.mock(EventEvaluator.class));
        appender.setLayout(null);
        appender.lastError = null;
        assertFalse("Missing layout – checkEntryConditions should return false",
                appender.checkEntryConditions());
        assertNotNull(appender.getLastError());
        assertTrue(appender.getLastError().contains("No layout"));

        // --------------------------------------------------------------------
        // 4. All required components present – should succeed.
        // --------------------------------------------------------------------
        appender.setLayout(Mockito.mock(Layout.class));
        appender.lastError = null;
        assertTrue("All conditions satisfied – checkEntryConditions should return true",
                appender.checkEntryConditions());
        assertNull("No error should be recorded when conditions are satisfied",
                appender.getLastError());
    }
}
