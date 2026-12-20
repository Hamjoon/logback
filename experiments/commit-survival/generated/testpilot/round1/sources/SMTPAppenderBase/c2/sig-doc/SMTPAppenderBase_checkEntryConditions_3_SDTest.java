package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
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
        appAll.setSmtpHost("localhost");
        appAll.setFrom("sender@example.com");
        appAll.setTo("receiver@example.com");
        appAll.setLayout(new SimpleLayout());
        appAll.start();
        assertTrue("When all required fields are set, checkEntryConditions() must return true",
                appAll.checkEntryConditions());

        // --------------------------------------------------------------------
        // 2. Missing SMTP host – should return false.
        // --------------------------------------------------------------------
        TestSMTPAppender appNoHost = new TestSMTPAppender();
        appNoHost.setFrom("sender@example.com");
        appNoHost.setTo("receiver@example.com");
        appNoHost.setLayout(new SimpleLayout());
        appNoHost.start();
        assertFalse("Missing SMTP host must cause checkEntryConditions() to return false",
                appNoHost.checkEntryConditions());

        // --------------------------------------------------------------------
        // 3. Missing 'from' address – should return false.
        // --------------------------------------------------------------------
        TestSMTPAppender appNoFrom = new TestSMTPAppender();
        appNoFrom.setSmtpHost("localhost");
        appNoFrom.setTo("receiver@example.com");
        appNoFrom.setLayout(new SimpleLayout());
        appNoFrom.start();
        assertFalse("Missing 'from' address must cause checkEntryConditions() to return false",
                appNoFrom.checkEntryConditions());

        // --------------------------------------------------------------------
        // 4. Missing 'to' address – should return false.
        // --------------------------------------------------------------------
        TestSMTPAppender appNoTo = new TestSMTPAppender();
        appNoTo.setSmtpHost("localhost");
        appNoTo.setFrom("sender@example.com");
        appNoTo.setLayout(new SimpleLayout());
        appNoTo.start();
        assertFalse("Missing 'to' address must cause checkEntryConditions() to return false",
                appNoTo.checkEntryConditions());

        // --------------------------------------------------------------------
        // 5. Missing layout – should return false.
        // --------------------------------------------------------------------
        TestSMTPAppender appNoLayout = new TestSMTPAppender();
        appNoLayout.setSmtpHost("localhost");
        appNoLayout.setFrom("sender@example.com");
        appNoLayout.setTo("receiver@example.com");
        // deliberately do NOT set a layout
        appNoLayout.start();
        assertFalse("Missing layout must cause checkEntryConditions() to return false",
                appNoLayout.checkEntryConditions());
    }
}
