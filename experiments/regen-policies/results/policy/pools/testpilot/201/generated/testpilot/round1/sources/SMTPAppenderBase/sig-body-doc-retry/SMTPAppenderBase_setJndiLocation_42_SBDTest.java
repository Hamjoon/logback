package ch.qos.logback.core.net;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.net.SMTPAppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setJndiLocation_42_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that
     * supplies dummy values for all abstract methods.  The test only
     * exercises the JNDI‑location getter/setter, so the rest of the
     * functionality can be no‑ops.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return null;
        }

        @Override
        public String getFrom() {
            return null;
        }

        @Override
        public String[] getTo() {
            return null;
        }

        @Override
        public String[] getCc() {
            return null;
        }

        @Override
        public String[] getBcc() {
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
        public String getSubject() {
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }

        @Override
        public CyclicBufferTracker<Object> getCyclicBufferTracker() {
            return null;
        }

        @Override
        public String getContentType() {
            return null;
        }
    }

    @Test
    public void testSetJndiLocation() {
        // Create a concrete SMTPAppender (a subclass of SMTPAppenderBase)
        DummySMTPAppender appender = new DummySMTPAppender();

        // Verify that the default JNDI location is non‑null (the class supplies a default)
        String defaultLocation = appender.getJndiLocation();
        assertNotNull("Default JNDI location should be non‑null", defaultLocation);

        // Set a custom JNDI location
        String customLocation = "java:global/mail/CustomSession";
        appender.setJndiLocation(customLocation);

        // The getter should now return the value we set
        assertEquals("JNDI location should be updated to the custom value",
                     customLocation, appender.getJndiLocation());
    }
}
