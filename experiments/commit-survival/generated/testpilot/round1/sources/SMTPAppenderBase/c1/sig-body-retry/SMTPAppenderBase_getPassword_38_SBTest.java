package ch.qos.logback.core.net;

import ch.qos.logback.classic.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getPassword_38_SBTest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase to allow instantiation.
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes.
        }

        // Required abstract method – a simple stub implementation is sufficient for this test.
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // The layout is not used in the password tests, so returning null is acceptable.
            return null;
        }
    }

    @Test
    public void testGetPassword() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the password should be null.
        assertNull("Password should be null before it is set", appender.getPassword());

        // Set a non‑null password and verify the getter returns the same value.
        String secret = "s3cr3tP@ssw0rd";
        appender.setPassword(secret);
        assertEquals("Getter should return the password that was set", secret, appender.getPassword());

        // Setting the password to null should be reflected by the getter.
        appender.setPassword(null);
        assertNull("Password should be null after being set to null", appender.getPassword());
    }
}
