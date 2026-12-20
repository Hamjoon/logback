package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpHost_14_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setSmtpHost}/{@code getSmtpHost}
     * methods.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are not testing actual logging behaviour.
        }

        @Override
        public Layout<Object> getLayout() {
            return null; // not needed for this test
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null; // not needed for this test
        }

        @Override
        public CyclicBufferTracker getCyclicBufferTracker() {
            return null; // not needed for this test
        }

        /**
         * {@link SMTPAppenderBase} declares this method as abstract. For the
         * purposes of this test we can simply return {@code null} because the
         * layout creation logic is not exercised.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSetSmtpHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify default is null
        assertNull("Default smtpHost should be null", appender.getSmtpHost());

        // Set a host name and verify the getter returns the same value
        String expectedHost = "mail.example.com";
        appender.setSmtpHost(expectedHost);
        assertEquals("smtpHost should be set to the value passed to setSmtpHost",
                     expectedHost, appender.getSmtpHost());

        // Change the host to a different value and verify again
        String anotherHost = "smtp.another.org";
        appender.setSmtpHost(anotherHost);
        assertEquals("smtpHost should reflect the most recent value set",
                     anotherHost, appender.getSmtpHost());
    }
}
