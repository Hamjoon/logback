package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpPort_18_SDTest {

    /**
     * A tiny concrete implementation of {@link SMTPAppenderBase} that satisfies the abstract
     * contract without adding any behaviour.  This allows us to instantiate the class so that
     * field initialisers (e.g. the default SMTP port) are executed – something that does not
     * happen when the class is mocked with {@code CALLS_REAL_METHODS}.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        public void start() {
            // invoke the super implementation so that any start‑up logic runs
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }
    }

    @Test
    public void testSetSmtpPort() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify the default SMTP port (the value defined in the source is 25)
        // -----------------------------------------------------------------
        DummySMTPAppender appender = new DummySMTPAppender();

        Field portField = SMTPAppenderBase.class.getDeclaredField("smtpPort");
        portField.setAccessible(true);
        int defaultPort = (int) portField.get(appender);
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // -----------------------------------------------------------------
        // 2. Change the port using the setter and verify the internal state
        // -----------------------------------------------------------------
        int newPort = 587; // a common alternative SMTP port
        appender.setSmtpPort(newPort);

        int updatedPort = (int) portField.get(appender);
        assertEquals("SMTP port should be updated to the value supplied to setSmtpPort()", newPort, updatedPort);
    }
}
