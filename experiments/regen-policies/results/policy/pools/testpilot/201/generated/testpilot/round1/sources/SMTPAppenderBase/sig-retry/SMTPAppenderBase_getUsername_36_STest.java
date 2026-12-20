package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getUsername_36_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and test the {@code getUsername()} accessor.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // --------------------------------------------------------------------
        // Boiler‑plate implementations of the abstract methods required by
        // {@link SMTPAppenderBase}. They return harmless defaults because the
        // test only exercises {@code getUsername()}.
        // --------------------------------------------------------------------
        @Override
        public String getSubjectStr(Object eventObject) {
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
        public String getSMTPProtocol() {
            return null;
        }

        @Override
        public boolean getSMTPDebug() {
            return false;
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
        public CyclicBufferTracker getCyclicBufferTracker() {
            return null;
        }

        @Override
        public String getContentType() {
            return null;
        }

        @Override
        public Layout<Object> makeNewToPatternLayout(String pattern) {
            // The real implementation would create a PatternLayout based on the
            // supplied pattern. For the purpose of this test we can simply
            // return null.
            return null;
        }

        // The abstract {@link AppenderBase} start/stop methods are already
        // concrete in the superclass, so no further overrides are needed.
    }

    @Test
    public void testGetUsername() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Initially the username should be null.
        assertNull("Username should be null before being set", appender.getUsername());

        // After setting a non‑null value, getUsername must return the same value.
        String expected = "testUser";
        appender.setUsername(expected);
        assertEquals("Username should match the value that was set", expected, appender.getUsername());

        // Setting the username back to null should be reflected.
        appender.setUsername(null);
        assertNull("Username should be null after being set to null", appender.getUsername());
    }
}
