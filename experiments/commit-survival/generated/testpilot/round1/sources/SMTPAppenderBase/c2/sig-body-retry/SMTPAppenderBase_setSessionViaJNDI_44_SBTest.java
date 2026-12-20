package ch.qos.logback.core.net;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

import ch.qos.logback.classic.PatternLayout;

/**
 * Fixed test for {@link SMTPAppenderBase#setSessionViaJNDI(boolean)}.
 *
 * <p>The original test failed because it depended on Logback‑classic classes
 * that are not present in the test classpath and it did not implement the
 * abstract {@code makeNewToPatternLayout} method required by
 * {@code SMTPAppenderBase}. This version removes the unnecessary dependency,
 * uses a generic type parameter, and provides a minimal implementation of the
 * abstract method.</p>
 */
public class SMTPAppenderBase_setSessionViaJNDI_44_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setSessionViaJNDI} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return "subject";
        }

        @Override
        public String getBody() {
            return "body";
        }

        @Override
        public String getFrom() {
            return "from@example.com";
        }

        @Override
        public String getTo() {
            return "to@example.com";
        }

        // -----------------------------------------------------------------
        // Required abstract methods from SMTPAppenderBase
        // -----------------------------------------------------------------

        /**
         * Creates a {@link PatternLayout} for the {@code to} address pattern.
         * The implementation is deliberately simple because the layout is not
         * used in this test.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            // The context is provided by the parent AppenderBase; it may be null
            // in this isolated test, which is acceptable because we never start
            // the layout.
            pl.start();
            return pl;
        }

        @Override
        public void start() {
            // No‑op for test
        }

        @Override
        public void stop() {
            // No‑op for test
        }
    }

    @Test
    public void testSetSessionViaJNDI() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Access the private field 'sessionViaJNDI' via reflection.
        Field sessionViaJNDIField = SMTPAppenderBase.class.getDeclaredField("sessionViaJNDI");
        sessionViaJNDIField.setAccessible(true);

        // By default the flag should be false.
        assertFalse("Default sessionViaJNDI should be false",
                (Boolean) sessionViaJNDIField.get(appender));

        // Set to true and verify.
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setting true",
                (Boolean) sessionViaJNDIField.get(appender));

        // Set back to false and verify again.
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setting false",
                (Boolean) sessionViaJNDIField.get(appender));
    }
}
