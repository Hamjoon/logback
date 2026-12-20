package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isSessionViaJNDI_43_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code isSessionViaJNDI()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            // A no‑op Layout implementation – the content is irrelevant for this test.
            return new Layout<Object>() {
                @Override public String doLayout(Object event) { return null; }
                @Override public String getFileHeader() { return null; }
                @Override public String getPresentationHeader() { return null; }
                @Override public String getPresentationFooter() { return null; }
                @Override public String getFileFooter() { return null; }
                @Override public String getContentType() { return null; }
                @Override public void start() {}
                @Override public void stop() {}
                @Override public boolean isStarted() { return true; }
            };
        }
    }

    @Test
    public void testIsSessionViaJNDI() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the flag should be false.
        assertFalse("Default sessionViaJNDI should be false", appender.isSessionViaJNDI());

        // After setting it to true, the getter must reflect the change.
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setter", appender.isSessionViaJNDI());

        // Setting it back to false must be reflected as well.
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after resetting", appender.isSessionViaJNDI());
    }
}
