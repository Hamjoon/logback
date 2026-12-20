package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPHost_15_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and test the {@code getSMTPHost()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the host handling logic.
        }

        /**
         * Provide a trivial {@link PatternLayoutBase} implementation required by
         * {@link SMTPAppenderBase}. The layout is never used in this test, so a
         * minimal stub that returns an empty string is sufficient.
         */
        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
            return new PatternLayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    // No formatting needed for the test.
                    return "";
                }
            };
        }
    }

    @Test
    public void testGetSMTPHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the SMTP host should be {@code null}.
        assertNull("Default SMTP host should be null", appender.getSMTPHost());

        // After setting a host, the getter must return the same value.
        String expectedHost = "smtp.example.org";
        appender.setSMTPHost(expectedHost);
        assertEquals("Getter should return the host that was set", expectedHost, appender.getSMTPHost());
    }
}
