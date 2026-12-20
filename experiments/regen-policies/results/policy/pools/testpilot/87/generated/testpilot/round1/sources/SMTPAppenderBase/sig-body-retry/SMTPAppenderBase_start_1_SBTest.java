package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.layout.PatternLayout;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;

import javax.mail.Session;

import static org.junit.Assert.*;

public class SMTPAppenderBase_start_1_SBTest {

    /**
     * Concrete subclass that exposes the protected members we need for the test
     * and allows us to control the Session creation.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // flag to see whether addError was invoked
        boolean errorAdded = false;

        // allow test to set the subject string via the public setter
        void setSubjectStr(String s) {
            this.setSubject(s);
        }

        // allow test to control the Session creation
        Session sessionToReturn = null;
        boolean useJndi = false;

        @Override
        protected Session lookupSessionInJNDI() {
            // not used in this test
            return null;
        }

        @Override
        protected Session buildSessionFromProperties() {
            return sessionToReturn;
        }

        @Override
        public Layout<Object> getLayout() {
            // a minimal layout – not used by start()
            PatternLayout<Object> pl = new PatternLayout<>();
            pl.setPattern("%msg");
            pl.start();
            return pl;
        }

        @Override
        protected EventEvaluator<Object> getEventEvaluator() {
            return null; // not needed for start()
        }

        @Override
        protected CyclicBufferTracker<Object> getCyclicBufferTracker() {
            return this.cbTracker;
        }

        @Override
        public void addError(String msg) {
            errorAdded = true;
            super.addError(msg);
        }

        // expose the subject layout for assertions
        Layout<Object> getSubjectLayout() {
            return this.subjectLayout;
        }

        // -----------------------------------------------------------------
        // SMTPAppenderBase has an abstract method that must be implemented.
        // -----------------------------------------------------------------
        @Override
        protected PatternLayout<Object> makeNewToPatternLayout(String pattern) {
            PatternLayout<Object> pl = new PatternLayout<>();
            pl.setPattern(pattern);
            pl.start();
            return pl;
        }
    }

    @Test
    public void testStart() {
        // --------------------------------------------------------------
        // 1. start() should fail when no Session can be obtained
        // --------------------------------------------------------------
        TestSMTPAppender appenderFail = new TestSMTPAppender();
        appenderFail.setSubjectStr("TestSubject");
        // sessionToReturn stays null → start() cannot obtain a Session
        appenderFail.start();

        assertFalse("Appender must not be started when Session is null", appenderFail.isStarted());
        assertTrue("addError should have been called", appenderFail.errorAdded);
        assertNull("Subject layout must remain null on failure", appenderFail.getSubjectLayout());

        // --------------------------------------------------------------
        // 2. start() should succeed when a Session is supplied
        // --------------------------------------------------------------
        TestSMTPAppender appenderSuccess = new TestSMTPAppender();
        appenderSuccess.setSubjectStr("TestSubject");
        // supply a dummy Session so start() can proceed
        appenderSuccess.sessionToReturn = Session.getDefaultInstance(System.getProperties());

        appenderSuccess.start();

        assertTrue("Appender must be started when a Session is available", appenderSuccess.isStarted());
        assertFalse("addError must not be called on successful start", appenderSuccess.errorAdded);
        assertNotNull("CyclicBufferTracker must be created", appenderSuccess.getCyclicBufferTracker());
        assertNotNull("Subject layout must be created", appenderSuccess.getSubjectLayout());
    }
}
