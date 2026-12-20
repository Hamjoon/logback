package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpPort_18_SDTest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} that implements the
     * abstract {@code makeNewToPatternLayout(String)} method. No other behaviour
     * is required for the {@code setSmtpPort} test.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test
        }

        @Override
        public void start() {
            // No‑op – not needed for this test
        }

        @Override
        public void stop() {
            // No‑op – not needed for this test
        }

        /**
         * The {@code SMTPAppenderBase} class declares this method as abstract.
         * For the purpose of this test we can return a simple {@link PatternLayout}
         * instance – the layout will never be used.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            // The context is required for a proper start; using the appender's
            // context is sufficient.
            layout.setContext(getContext());
            layout.start();
            return layout;
        }
    }

    /**
     * Helper that uses reflection to read the private {@code smtpPort} field
     * from {@link SMTPAppenderBase}. This avoids having to rely on any public
     * accessor that does not exist.
     */
    private static int getSmtpPort(SMTPAppenderBase<?> appender) throws Exception {
        Field f = SMTPAppenderBase.class.getDeclaredField("smtpPort");
        f.setAccessible(true);
        return (int) f.get(appender);
    }

    @Test
    public void testSetSmtpPort() throws Exception {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Verify the default port (as defined in SMTPAppenderBase) is 25
        assertEquals("Default SMTP port should be 25", 25, getSmtpPort(appender));

        // Change the port to a typical submission port and verify the change
        appender.setSmtpPort(587);
        assertEquals("SMTP port should be updated to 587", 587, getSmtpPort(appender));

        // Setting the port to an arbitrary positive value should also be reflected
        appender.setSmtpPort(2525);
        assertEquals("SMTP port should be updated to 2525", 2525, getSmtpPort(appender));

        // Even a non‑standard (including zero) value is accepted – the method
        // does not perform validation, it simply stores the supplied int.
        appender.setSmtpPort(0);
        assertEquals("SMTP port should be updated to 0", 0, getSmtpPort(appender));

        appender.setSmtpPort(-1);
        assertEquals("SMTP port should be updated to -1", -1, getSmtpPort(appender));
    }
}
