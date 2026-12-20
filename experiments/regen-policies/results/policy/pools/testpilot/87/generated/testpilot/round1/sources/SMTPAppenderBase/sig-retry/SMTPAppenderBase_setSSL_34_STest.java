package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSSL_34_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class MySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return "Test Subject";
        }

        @Override
        public String getFrom() {
            return "from@example.com";
        }

        // These methods are not abstract in the current version of SMTPAppenderBase,
        // so we do not annotate them with @Override.
        public String getTo() {
            return "to@example.com";
        }

        public String getCc() {
            return null;
        }

        public String getBcc() {
            return null;
        }

        @Override
        public String getSMTPHost() {
            return "localhost";
        }

        @Override
        public int getSMTPPort() {
            return 25;
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        // Required abstract method in the current version of SMTPAppenderBase
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            // The context is provided by the parent class; ensure it is set before starting.
            pl.setContext(getContext());
            pl.start();
            return pl;
        }
    }

    @Test
    public void testSetSSL() {
        MySMTPAppender appender = new MySMTPAppender();

        // default value should be false
        assertFalse("SSL should be disabled by default", appender.isSSL());

        // enable SSL and verify
        appender.setSSL(true);
        assertTrue("SSL should be enabled after setSSL(true)", appender.isSSL());

        // disable SSL again and verify
        appender.setSSL(false);
        assertFalse("SSL should be disabled after setSSL(false)", appender.isSSL());
    }
}
