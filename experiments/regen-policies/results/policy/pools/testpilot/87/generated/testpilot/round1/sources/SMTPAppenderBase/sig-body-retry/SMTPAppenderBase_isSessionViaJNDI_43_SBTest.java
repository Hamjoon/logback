package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_isSessionViaJNDI_43_SBTest {

    /**
     * A concrete implementation of {@link SMTPAppenderBase} that provides a
     * minimal implementation of the abstract {@code makeNewToPatternLayout}
     * method. No additional behaviour is required for this test.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we never actually log anything in this test.
        }

        /**
         * The {@code SMTPAppenderBase} class declares this method as abstract.
         * For the purpose of the test we can return a simple {@link PatternLayout}
         * instance; the layout will never be used.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            // The context is required for a fully‑initialised layout, but it
            // is safe to leave it null for this test because the layout is never started.
            return layout;
        }
    }

    @Test
    public void testIsSessionViaJNDI() {
        TestAppender appender = new TestAppender();

        // By default the flag should be false.
        assertFalse("Default sessionViaJNDI should be false", appender.isSessionViaJNDI());

        // Set the flag to true and verify the getter reflects the change.
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setting it", appender.isSessionViaJNDI());

        // Set the flag back to false and verify again.
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after resetting it", appender.isSessionViaJNDI());
    }
}
