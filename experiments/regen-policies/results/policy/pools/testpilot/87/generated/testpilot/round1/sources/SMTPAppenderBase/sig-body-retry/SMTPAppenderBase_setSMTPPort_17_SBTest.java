package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSMTPPort(int)}.
 */
public class SMTPAppenderBase_setSMTPPort_17_SBTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the protected {@code smtpPort} field.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op – we only need a concrete class for testing
        }

        /**
         * {@link SMTPAppenderBase} requires subclasses to provide a concrete
         * {@link PatternLayout} implementation.  For the purpose of this test we
         * simply create a {@link PatternLayout}, set the supplied pattern and
         * start it.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            // the context is required for proper initialization
            layout.setContext(getContext());
            layout.start();
            return layout;
        }
    }

    @Test
    public void testSetSMTPPort() throws Exception {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Verify the default SMTP port (Logback defaults to 25)
        int defaultPort = (int) getField(appender, "smtpPort");
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // Change the port using the public setter
        appender.setSMTPPort(587);

        // Verify that the internal field was updated
        int updatedPort = (int) getField(appender, "smtpPort");
        assertEquals("SMTP port should be updated to the value passed to setSMTPPort", 587, updatedPort);
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
