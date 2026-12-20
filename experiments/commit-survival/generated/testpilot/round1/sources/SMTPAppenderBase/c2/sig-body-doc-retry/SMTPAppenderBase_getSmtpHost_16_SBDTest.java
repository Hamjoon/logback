package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpHost_16_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code getSmtpHost()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        /**
         * {@inheritDoc}
         * <p>
         * The real {@code SMTPAppenderBase} declares this method as abstract.
         * For the purpose of the test we only need a simple {@link PatternLayout}
         * that is correctly initialised.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            // the context is required for the layout to start correctly
            layout.setContext(getContext());
            layout.start();
            return layout;
        }
    }

    @Test
    public void testGetSmtpHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the smtpHost should be null
        assertNull("smtpHost should be null before it is set", appender.getSmtpHost());

        // Set a host and verify the getter returns the same value
        String expectedHost = "smtp.example.org";
        appender.setSmtpHost(expectedHost);
        assertEquals("smtpHost getter should return the value set via setter",
                     expectedHost, appender.getSmtpHost());
    }
}
