package ch.qos.logback.core.net;

import ch.qos.logback.classic.net.SMTPAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setAsynchronousSending_28_SBDTest {

    @Test
    public void testSetAsynchronousSending() {
        // Use the concrete SMTPAppender (subclass of SMTPAppenderBase) to exercise the method.
        SMTPAppender appender = new SMTPAppender();

        // By default the appender sends mail asynchronously.
        assertTrue("Default asynchronousSending should be true", appender.isAsynchronousSending());

        // Switch to synchronous sending and verify the flag changes.
        appender.setAsynchronousSending(false);
        assertFalse("asynchronousSending should be false after setting to false", appender.isAsynchronousSending());

        // Switch back to asynchronous sending and verify again.
        appender.setAsynchronousSending(true);
        assertTrue("asynchronousSending should be true after setting to true", appender.isAsynchronousSending());
    }
}
