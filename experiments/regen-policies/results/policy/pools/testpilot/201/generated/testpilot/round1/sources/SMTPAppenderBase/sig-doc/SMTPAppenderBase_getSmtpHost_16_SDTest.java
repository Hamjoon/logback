package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpHost_16_SDTest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }

        @Override
        public CyclicBufferTracker getCyclicBufferTracker() {
            return null;
        }
    }

    @Test
    public void testGetSmtpHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the SMTP host should be null
        assertNull("SMTP host should be null before it is set", appender.getSmtpHost());

        // Set a host and verify the getter returns the same value
        String expectedHost = "smtp.example.com";
        appender.setSmtpHost(expectedHost);
        assertEquals("SMTP host getter should return the value set via setter",
                expectedHost, appender.getSmtpHost());

        // Setting the host to null should result in a null return value
        appender.setSmtpHost(null);
        assertNull("SMTP host should be null after being set to null", appender.getSmtpHost());
    }
}
