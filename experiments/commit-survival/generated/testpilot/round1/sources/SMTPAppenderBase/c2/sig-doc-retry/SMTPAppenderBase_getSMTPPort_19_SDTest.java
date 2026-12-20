package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPPort_19_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code getSMTPPort()} / {@code setSMTPPort(int)}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // Required abstract method – a dummy implementation is sufficient for the test.
        @Override
        protected String getSubjectStr(Object event) {
            return "dummy-subject";
        }

        // The base class also declares an abstract method for creating a pattern layout.
        // For the purpose of this test we can simply return {@code null}.
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }

        // The base class expects a layout; we provide a no‑op layout to satisfy it.
        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public void setLayout(Layout<Object> layout) {
            // no‑op for this test
        }
    }

    @Test
    public void testGetSMTPPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default Logback uses port 25 for SMTP.
        assertEquals("Default SMTP port should be 25", 25, appender.getSMTPPort());

        // Change the port and verify the getter reflects the new value.
        int customPort = 587;
        appender.setSMTPPort(customPort);
        assertEquals("SMTP port should reflect the value set via setSMTPPort", customPort, appender.getSMTPPort());
    }
}
