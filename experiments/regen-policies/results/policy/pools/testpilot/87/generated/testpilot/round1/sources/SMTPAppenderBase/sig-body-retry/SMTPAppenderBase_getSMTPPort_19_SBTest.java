package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPPort_19_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code getSMTPPort()}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // No‑op implementations of the abstract members required by AppenderBase
        @Override
        protected void append(Object eventObject) {
            // no logging needed for this test
        }

        @Override
        public void start() {
            // nothing to start
        }

        @Override
        public void stop() {
            // nothing to stop
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public void setLayout(Layout<Object> layout) {
            // not needed for this test
        }

        // Required abstract method from SMTPAppenderBase
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // For the purpose of this test we can simply return null
            return null;
        }
    }

    @Test
    public void testGetSMTPPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default Logback uses port 25 for SMTP
        assertEquals("Default SMTP port should be 25", 25, appender.getSMTPPort());

        // Change the port and verify the getter reflects the new value
        int customPort = 587;
        appender.setSMTPPort(customPort);
        assertEquals("SMTP port should reflect the value set via setSMTPPort()", customPort,
                appender.getSMTPPort());
    }
}
