package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SMTPAppenderBase#setSessionViaJNDI(boolean)}.
 *
 * The test uses a concrete subclass that implements the abstract
 * {@code makeNewToPatternLayout(String)} method and exposes the
 * {@code sessionViaJNDI} flag via a public accessor that uses reflection,
 * because the field is private in {@link SMTPAppenderBase}.
 */
public class SMTPAppenderBase_setSessionViaJNDI_44_STest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} that provides
     * a public accessor for the private {@code sessionViaJNDI} field and
     * implements the required abstract method.
     */
    private static class TestableSMTPAppender extends SMTPAppenderBase<Object> {
        private static final long serialVersionUID = 1L;

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }

        /**
         * Implements the abstract method required by {@link SMTPAppenderBase}.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            // The layout needs a context; use the appender's context.
            layout.setContext(getContext());
            layout.start();
            return layout;
        }

        /**
         * Returns the value of the private {@code sessionViaJNDI} field using reflection.
         */
        public boolean isSessionViaJNDI() {
            try {
                java.lang.reflect.Field f = SMTPAppenderBase.class.getDeclaredField("sessionViaJNDI");
                f.setAccessible(true);
                return (boolean) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException("Unable to access sessionViaJNDI field", e);
            }
        }
    }

    @Test
    public void testSetSessionViaJNDI() {
        TestableSMTPAppender appender = new TestableSMTPAppender();

        // By default the flag should be false (the default value in the class).
        assertFalse("Default sessionViaJNDI should be false", appender.isSessionViaJNDI());

        // Enable JNDI lookup.
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setting to true", appender.isSessionViaJNDI());

        // Disable JNDI lookup again.
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setting to false", appender.isSessionViaJNDI());
    }
}
