package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSubject_10_STest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // no‑op for testing
        }
    }

    @Test
    public void testGetSubject() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // 1. When no subject is set, getSubject() should return null
        assertNull("Subject should be null before it is set", appender.getSubject());

        // 2. After setting a subject, getSubject() must return the exact value
        String expectedSubject = "Test SMTP Subject";
        appender.setSubject(expectedSubject);
        assertEquals("Subject should match the value set via setSubject()", expectedSubject, appender.getSubject());
    }
}
