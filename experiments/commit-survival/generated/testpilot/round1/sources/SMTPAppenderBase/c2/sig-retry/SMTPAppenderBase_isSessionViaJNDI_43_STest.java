package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.PatternLayout;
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
            // Use LayoutBase which already implements the ContextAware methods.
            return new LayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return null;
                }
            };
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // The pattern layout is not needed for this test; a simple stub is enough.
            PatternLayout<Object> pl = new PatternLayout<>();
            pl.setPattern(pattern);
            return pl;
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
