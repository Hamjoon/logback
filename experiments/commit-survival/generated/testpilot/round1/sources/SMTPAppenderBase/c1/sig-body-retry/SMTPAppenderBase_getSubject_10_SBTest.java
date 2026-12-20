package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSubject_10_SBTest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test
            return null;
        }
    }

    @Test
    public void testGetSubject() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the subject should be null
        assertNull("Subject should be null before it is set", appender.getSubject());

        // Set a subject and verify that getSubject returns the same value
        String expectedSubject = "Test Subject";
        appender.setSubject(expectedSubject);
        assertEquals("Subject returned by getSubject() should match the value set via setSubject()",
                     expectedSubject, appender.getSubject());
    }
}
