package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setJndiLocation(String)}.
 */
public class SMTPAppenderBase_setJndiLocation_42_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it. All abstract methods are stubbed with harmless defaults.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        public void start() {
            // no‑op for testing
        }

        @Override
        public void stop() {
            // no‑op for testing
        }

        @Override
        public String getSubject() {
            return null;
        }

        @Override
        public String getFrom() {
            return null;
        }

        @Override
        public String getTo() {
            return null;
        }

        @Override
        public String getCc() {
            return null;
        }

        @Override
        public String getBcc() {
            return null;
        }

        @Override
        public String getSMTPHost() {
            return null;
        }

        @Override
        public int getSMTPPort() {
            return 0;
        }

        @Override
        public String getSMTPUsername() {
            return null;
        }

        @Override
        public String getSMTPPassword() {
            return null;
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }

        @Override
        public int getBufferSize() {
            return 0;
        }

        @Override
        public CyclicBufferTracker getCyclicBufferTracker() {
            return null;
        }
    }

    /**
     * Retrieves the value of the private {@code jndiLocation} field from an
     * {@link SMTPAppenderBase} instance using reflection.
     */
    private static String getJndiLocation(SMTPAppenderBase<?> appender) throws Exception {
        Field field = SMTPAppenderBase.class.getDeclaredField("jndiLocation");
        field.setAccessible(true);
        return (String) field.get(appender);
    }

    @Test
    public void testSetJndiLocation() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default JNDI location as defined by the class.
        String defaultLocation = "java:comp/env/mail/Session";
        assertEquals("Default JNDI location should match the class default",
                defaultLocation, getJndiLocation(appender));

        // Change the JNDI location and verify that the setter updates the field.
        String newLocation = "java:global/mail/Session";
        appender.setJndiLocation(newLocation);
        assertEquals("JNDI location should be updated by setJndiLocation",
                newLocation, getJndiLocation(appender));
    }
}
