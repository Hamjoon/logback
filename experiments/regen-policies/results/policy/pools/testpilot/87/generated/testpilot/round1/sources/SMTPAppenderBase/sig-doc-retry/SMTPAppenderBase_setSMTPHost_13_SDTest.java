package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPHost_13_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setSMTPHost} method.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected Layout<Object> makeSubjectLayout() {
            // No subject layout needed for this test.
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String toPattern) {
            // No pattern layout needed for this test.
            return null;
        }

        @Override
        protected Layout<Object> makeNewFromPatternLayout(String fromPattern) {
            // No pattern layout needed for this test.
            return null;
        }

        @Override
        protected Layout<Object> makeNewSubjectPatternLayout(String subjectPattern) {
            // No pattern layout needed for this test.
            return null;
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb, String from, String to, String subject) {
            // No actual sending required for the test.
        }

        @Override
        public void start() {
            // No‑op – we do not need the full start‑up logic.
        }

        @Override
        public void stop() {
            // No‑op.
        }
    }

    @Test
    public void testSetSMTPHost() throws Exception {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Set a non‑null host and verify the internal field is updated.
        String host = "smtp.example.com";
        appender.setSMTPHost(host);

        Field smtpHostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
        smtpHostField.setAccessible(true);
        assertEquals(host, smtpHostField.get(appender));

        // Set the host to null and verify the field becomes null.
        appender.setSMTPHost(null);
        assertNull(smtpHostField.get(appender));
    }
}
