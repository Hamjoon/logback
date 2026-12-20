package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setPassword_39_SBTest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase to allow instantiation.
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public Layout<Object> getLayout() {
            return null; // layout is not needed for this test
        }

        @Override
        public String getSubject() {
            return null; // subject is not needed for this test
        }

        // The abstract method that must be implemented; not needed for this test,
        // so we simply return null.
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSetPassword() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify that a non‑null password is stored correctly.
        String pwd = "s3cr3tP@ssw0rd";
        appender.setPassword(pwd);
        assertEquals("Password should be set to the provided value", pwd, appender.getPassword());

        // Verify that setting the password to null clears the stored value.
        appender.setPassword(null);
        assertNull("Password should be null after setting null", appender.getPassword());
    }
}
