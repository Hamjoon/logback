package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSubject_12_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that
     * exposes the protected {@code subjectStr} field via a getter.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op – we only need the class to be concrete for the test
        }

        String getSubjectStr() {
            return this.subjectStr;
        }
    }

    @Test
    public void testSetSubject() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // regular (non‑null) subject
        String expected = "Test Subject";
        appender.setSubject(expected);
        assertEquals("Subject should be stored unchanged", expected, appender.getSubjectStr());

        // null subject – the field should simply become null
        appender.setSubject(null);
        assertNull("Subject should be null after setting null", appender.getSubjectStr());
    }
}
