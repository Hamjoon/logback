package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isSSL_33_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            // A trivial layout that never gets used in this test.
            return new PatternLayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return "";
                }
            };
        }
    }

    @Test
    public void testIsSSL() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the SSL flag should be false.
        assertFalse("SSL should be disabled by default", appender.isSSL());

        // Enable SSL and verify the getter reflects the change.
        appender.setSSL(true);
        assertTrue("SSL should be enabled after setSSL(true)", appender.isSSL());

        // Disable SSL again and verify.
        appender.setSSL(false);
        assertFalse("SSL should be disabled after setSSL(false)", appender.isSSL());
    }
}
