package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getPassword_38_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code getPassword()} method.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public Layout<Object> getLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // Not needed for this test
            return null;
        }
    }

    @Test
    public void testGetPassword() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // By default the password should be null
        assertNull("Password should be null before it is set", appender.getPassword());

        // Set a password and verify that the getter returns the same value
        String expectedPassword = "s3cr3tP@ssw0rd";
        appender.setPassword(expectedPassword);
        assertEquals(
                "Password returned by getPassword() should match the value set via setPassword()",
                expectedPassword,
                appender.getPassword()
        );
    }
}
