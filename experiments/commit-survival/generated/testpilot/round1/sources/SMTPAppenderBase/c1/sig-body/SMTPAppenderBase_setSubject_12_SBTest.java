package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SMTPAppenderBase;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSubject_12_SBTest {

    // Minimal concrete subclass of SMTPAppenderBase to expose the protected field.
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for testing purposes.
        }

        // Expose the protected subjectStr for verification.
        public String getSubjectStr() {
            return this.subjectStr;
        }
    }

    @Test
    public void testSetSubject() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify normal string assignment.
        String expected = "Test Subject";
        appender.setSubject(expected);
        assertEquals("Subject should be set to the provided value", expected, appender.getSubjectStr());

        // Verify that setting null clears the subject.
        appender.setSubject(null);
        assertNull("Subject should be null after setting null", appender.getSubjectStr());
    }
}
