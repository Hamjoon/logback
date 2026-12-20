package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link SMTPAppenderBase#getSMTPPort()}.
 *
 * The original test failed because {@link SMTPAppenderBase} has an additional
 * abstract method {@code makeNewToPatternLayout(String)} that was not
 * implemented, and some of the overridden methods (e.g. {@code getTo()})
 * are not abstract in the current Logback version.  This version provides a
 * minimal concrete subclass that implements the required abstract methods
 * only.
 */
public class SMTPAppenderBase_getSMTPPort_19_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and test the {@code getSMTPPort()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return null;
        }

        @Override
        public String getFrom() {
            return null;
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        /**
         * The only abstract method that needs to be supplied for the current
         * Logback version.  It creates a {@link PatternLayout} for the "to"
         * address pattern.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            // The context is provided by the parent AppenderBase class.
            pl.setContext(getContext());
            pl.start();
            return pl;
        }
    }

    @Test
    public void testGetSMTPPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default Logback uses port 25 for SMTP.
        assertEquals("Default SMTP port should be 25", 25, appender.getSMTPPort());

        // Change the port via the public setter and verify the alias getter reflects it.
        appender.setSmtpPort(587);
        assertEquals("Custom SMTP port should be returned by getSMTPPort()", 587, appender.getSMTPPort());

        // Verify that the original getter (getSmtpPort) is consistent with the alias.
        assertEquals("Alias getter should match the primary getter", appender.getSmtpPort(), appender.getSMTPPort());
    }
}
