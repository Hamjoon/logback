package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPHost_13_SBDTest {

    /**
     * Minimal concrete implementation of the abstract {@link SMTPAppenderBase}
     * so that we can instantiate it for testing the {@code setSMTPHost} method.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public void doAppend(Object eventObject) {
            // no‑op for test
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public void setLayout(Layout<Object> layout) {
            // no‑op for test
        }

        /**
         * The only abstract method that {@link SMTPAppenderBase} requires
         * subclasses to implement. For the purpose of this test we can simply
         * return {@code null} because the layout is never used.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSetSMTPHost() throws Exception {
        // Arrange
        DummySMTPAppender appender = new DummySMTPAppender();
        String expectedHost = "smtp.test.example.com";

        // Act
        appender.setSMTPHost(expectedHost);

        // Assert – use reflection to read the protected field that stores the host
        java.lang.reflect.Field smtpHostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
        smtpHostField.setAccessible(true);
        String actualHost = (String) smtpHostField.get(appender);

        assertEquals("SMTP host should be stored exactly as supplied", expectedHost, actualHost);
    }
}
