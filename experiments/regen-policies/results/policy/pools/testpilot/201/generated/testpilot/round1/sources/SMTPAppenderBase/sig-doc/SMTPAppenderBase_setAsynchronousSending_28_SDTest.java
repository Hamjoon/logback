package ch.qos.logback.core.net;

import ch.qos.logback.classic.net.SMTPAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setAsynchronousSending_28_SDTest {

    @Test
    public void testSetAsynchronousSending() {
        // Use the concrete implementation provided by logback‑classic
        SMTPAppender appender = new SMTPAppender();

        // By default the appender sends mail asynchronously
        assertTrue("Default should be asynchronous", appender.isAsynchronousSending());

        // Switch to synchronous sending and verify the change
        appender.setAsynchronousSending(false);
        assertFalse("After setting to false it should be synchronous", appender.isAsynchronousSending());

        // Switch back to asynchronous sending and verify again
        appender.setAsynchronousSending(true);
        assertTrue("After setting to true it should be asynchronous again", appender.isAsynchronousSending());
    }
}
