package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SMTPAppenderBase;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setAsynchronousSending_28_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     * The abstract methods {@code makeSubject} and {@code makeBody} are implemented with
     * simple stub values because the test only exercises the asynchronous‑sending flag.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<ILoggingEvent> {
        @Override
        protected String makeSubject(ILoggingEvent event) {
            return "test-subject";
        }

        @Override
        protected String makeBody(ILoggingEvent event) {
            return "test-body";
        }
    }

    @Test
    public void testSetAsynchronousSending() {
        // Use the concrete test implementation
        TestSMTPAppender appender = new TestSMTPAppender();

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
