package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSubject_10_SDTest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase for testing purposes.
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op: we are only interested in the subject handling logic.
        }

        // The abstract methods required by SMTPAppenderBase.
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // For the purpose of this test a null layout is sufficient.
            return null;
        }

        @Override
        protected PatternLayout makeNewSubjectPatternLayout(String pattern) {
            // For the purpose of this test a null layout is sufficient.
            return null;
        }
    }

    @Test
    public void testGetSubject() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the subject should be null.
        assertNull("Subject should be null before it is set", appender.getSubject());

        // Set a concrete subject and verify that the getter returns the same value.
        String expectedSubject = "Test email subject";
        appender.setSubject(expectedSubject);
        assertEquals("Getter should return the subject that was set", expectedSubject, appender.getSubject());
    }
}
