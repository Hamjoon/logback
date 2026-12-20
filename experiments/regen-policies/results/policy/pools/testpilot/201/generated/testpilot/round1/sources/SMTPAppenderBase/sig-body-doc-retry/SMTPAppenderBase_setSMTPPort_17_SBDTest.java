package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPPort_17_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setSMTPPort} method.
     *
     * The only abstract method that must be supplied is {@code makeNewToPatternLayout},
     * which creates a {@link Layout} for the given pattern. For the purpose of this
     * test a simple {@link PatternLayout} is sufficient.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the configuration behaviour.
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Create a basic PatternLayout that can be used by the base class.
            PatternLayout<Object> layout = new PatternLayout<>();
            layout.setPattern(pattern);
            layout.start();          // start the layout so it is ready for use
            return layout;
        }
    }

    @Test
    public void testSetSMTPPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default SMTP port (as defined in the source: 25)
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port using the alias method setSMTPPort(int)
        int newPort = 587;
        appender.setSMTPPort(newPort);

        // The getter should now reflect the new value
        assertEquals("SMTP port should be updated by setSMTPPort", newPort, appender.getSmtpPort());
    }
}
