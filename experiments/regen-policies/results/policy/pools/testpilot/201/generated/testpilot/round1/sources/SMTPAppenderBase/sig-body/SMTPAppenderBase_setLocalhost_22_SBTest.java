package ch.qos.logback.core.net;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setLocalhost_22_SBTest {

    @Test
    public void testSetLocalhost() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<ILoggingEvent> appender = new SMTPAppenderBase<ILoggingEvent>() {
            @Override
            protected void append(ILoggingEvent eventObject) {
                // no‑op
            }

            @Override
            protected void start() {
                // no‑op
            }

            @Override
            protected void stop() {
                // no‑op
            }

            @Override
            protected void sendBuffer(CyclicBuffer<ILoggingEvent> cb) {
                // no‑op
            }

            @Override
            protected String getSubject() {
                return null;
            }

            @Override
            protected String getFrom() {
                return null;
            }

            @Override
            protected String getTo() {
                return null;
            }

            @Override
            protected String getCc() {
                return null;
            }

            @Override
            protected String getBcc() {
                return null;
            }

            @Override
            protected String getSMTPHost() {
                return null;
            }

            @Override
            protected int getSMTPPort() {
                return 0;
            }

            @Override
            protected boolean getSTARTTLS() {
                return false;
            }

            @Override
            protected boolean getSSL() {
                return false;
            }

            @Override
            protected String getUsername() {
                return null;
            }

            @Override
            protected String getPassword() {
                return null;
            }

            @Override
            protected String getCharset() {
                return null;
            }

            @Override
            protected String getLayout() {
                return null;
            }
        };

        // Initially the localhost property should be null
        assertNull("localhost should be null before being set", appender.getLocalhost());

        // Set a new localhost value and verify it is stored correctly
        String expectedHost = "my.localhost.example.com";
        appender.setLocalhost(expectedHost);
        assertEquals("localhost should be updated to the value passed to setLocalhost",
                     expectedHost, appender.getLocalhost());
    }
}
