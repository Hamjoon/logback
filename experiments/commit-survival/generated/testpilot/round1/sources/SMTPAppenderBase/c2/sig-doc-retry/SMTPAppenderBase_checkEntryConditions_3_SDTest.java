package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_checkEntryConditions_3_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and invoke {@code checkEntryConditions()}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) throws Exception {
            // No‑op – we are only interested in the entry‑condition logic.
        }

        /**
         * The abstract {@code makeNewToPatternLayout} method must be implemented.
         * For the purpose of this test a simple {@link PatternLayout} that is
         * correctly initialised is sufficient.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            // the context is required for a PatternLayout to start correctly
            pl.setContext(getContext());
            pl.start();
            return pl;
        }
    }

    /**
     * Very small {@link LayoutBase} implementation that satisfies the layout
     * requirement of {@code SMTPAppenderBase}.
     */
    private static class SimpleLayout extends LayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            return "";
        }
    }

    @Test
    public void testCheckEntryConditions() {
        // --------------------------------------------------------------------
        // 1. All required properties are set – should return true.
        // --------------------------------------------------------------------
        TestSMTPAppender appAll = new TestSMTPAppender();
        appAll.setSMTPHost("localhost");
        appAll.setFrom("sender@example.com");
        appAll.addTo("receiver@example.com");
        appAll.setLayout(new SimpleLayout());
        appAll.start();
        assertTrue("When all required fields are set, checkEntryConditions() must return true",
                appAll.checkEntryConditions());

        // --------------------------------------------------------------------
        // 2. Missing SMTP host – should return false.
        // --------------------------------------------------------------------
        TestSMTPAppender appNoHost = new TestSMTPAppender();
        appNoHost.setFrom("sender@example.com");
        appNoHost.addTo("receiver@example.com");
        appNoHost.setLayout(new SimpleLayout());
        appNoHost.start();
        assertFalse("Missing SMTP host must cause checkEntryConditions() to return false",
                appNoHost.checkEntryConditions());

        // --------------------------------------------------------------------
        // 3. Missing 'from' address – should return false.
        // --------------------------------------------------------------------
        TestSMTPAppender appNoFrom = new TestSMTPAppender();
        appNoFrom.setSMTPHost("localhost");
        appNoFrom.addTo("receiver@example.com");
        appNoFrom.setLayout(new SimpleLayout());
        appNoFrom.start();
        assertFalse("Missing 'from' address must cause checkEntryConditions() to return false",
                appNoFrom.checkEntryConditions());

        // --------------------------------------------------------------------
        // 4. Missing 'to' address – should return false.
        // --------------------------------------------------------------------
        TestSMTPAppender appNoTo = new TestSMTPAppender();
        appNoTo.setSMTPHost("localhost");
        appNoTo.setFrom("sender@example.com");
        appNoTo.setLayout(new SimpleLayout());
        appNoTo.start();
        assertFalse("Missing 'to' address must cause checkEntryConditions() to return false",
                appNoTo.checkEntryConditions());

        // --------------------------------------------------------------------
        // 5. Missing layout – should return false.
        // --------------------------------------------------------------------
        TestSMTPAppender appNoLayout = new TestSMTPAppender();
        appNoLayout.setSMTPHost("localhost");
        appNoLayout.setFrom("sender@example.com");
        appNoLayout.addTo("receiver@example.com");
        // deliberately do NOT set a layout
        appNoLayout.start();
        assertFalse("Missing layout must cause checkEntryConditions() to return false",
                appNoLayout.checkEntryConditions());
    }
}
