package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPHost_15_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code getSMTPHost()}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // The abstract methods required by SMTPAppenderBase.

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public void setLayout(Layout<Object> layout) {
            // no‑op for the test
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return null;
        }

        @Override
        public void setSubjectLayout(Layout<Object> subjectLayout) {
            // no‑op for the test
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // The test does not need a real layout, so we simply return null.
            return null;
        }

        // The remaining abstract methods from AppenderBase are already
        // implemented (no‑op) in the superclass, so nothing else is needed.
    }

    @Test
    public void testGetSMTPHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the host should be null.
        assertNull("SMTP host should be null before it is set", appender.getSMTPHost());

        // Set a host using the public setter.
        String expectedHost = "smtp.example.org";
        appender.setSMTPHost(expectedHost);

        // Verify that the alias method returns the same value.
        assertEquals("getSMTPHost() should return the value set via setSMTPHost",
                expectedHost, appender.getSMTPHost());

        // Also verify that the original getter (getSmtpHost) returns the same value.
        assertEquals("getSmtpHost() should be consistent with getSMTPHost()",
                expectedHost, appender.getSmtpHost());
    }
}
