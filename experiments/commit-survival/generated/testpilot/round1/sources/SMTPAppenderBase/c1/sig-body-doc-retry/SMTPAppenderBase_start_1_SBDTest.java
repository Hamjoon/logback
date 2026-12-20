package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.mail.Session;
import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#start()}.
 */
public class SMTPAppenderBase_start_1_SBDTest {

    /**
     * A concrete subclass that allows us to control the behaviour of the
     * protected methods used by {@code start()}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // controllable return values
        private Session sessionJndi;
        private Session sessionProps;
        private Layout<Object> subjectLayoutMock;

        // capture error messages
        private String errorMessage;

        void setSessionJndi(Session s) {
            this.sessionJndi = s;
        }

        void setSessionProps(Session s) {
            this.sessionProps = s;
        }

        void setSubjectLayoutMock(Layout<Object> l) {
            this.subjectLayoutMock = l;
        }

        @Override
        protected Session lookupSessionInJNDI() {
            return sessionJndi;
        }

        @Override
        protected Session buildSessionFromProperties() {
            return sessionProps;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // ignore the subject string – we just return the mock layout
            return subjectLayoutMock;
        }

        /**
         * The base class requires this abstract method; for the purpose of the
         * test we can safely return {@code null} because the layout is never
         * used.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }

        @Override
        public void addError(String msg) {
            this.errorMessage = msg;
            super.addError(msg);
        }

        String getErrorMessage() {
            return errorMessage;
        }
    }

    @Test
    public void testStart() throws Exception {
        // --------------------------------------------------------------
        // Successful start (session obtained via properties)
        // --------------------------------------------------------------
        TestSMTPAppender successAppender = new TestSMTPAppender();
        successAppender.setSessionViaJNDI(false);                     // use properties
        Session mockSession = Mockito.mock(Session.class);
        successAppender.setSessionProps(mockSession);                  // non‑null session
        successAppender.setSubject("Test subject");
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        successAppender.setSubjectLayoutMock(mockLayout);

        successAppender.start();

        // appender should be marked as started
        assertTrue("Appender should be started", successAppender.isStarted());

        // a CyclicBufferTracker should have been created
        Field cbTrackerField = SMTPAppenderBase.class.getDeclaredField("cbTracker");
        cbTrackerField.setAccessible(true);
        Object cbTracker = cbTrackerField.get(successAppender);
        assertNotNull("CyclicBufferTracker should be non‑null after start()", cbTracker);

        // subjectLayout should be set (our mock)
        Field subjectLayoutField = SMTPAppenderBase.class.getDeclaredField("subjectLayout");
        subjectLayoutField.setAccessible(true);
        Object subjectLayout = subjectLayoutField.get(successAppender);
        assertSame("Subject layout should be the mock layout supplied", mockLayout, subjectLayout);

        // no error should have been recorded
        assertNull("No error should be recorded on successful start", successAppender.getErrorMessage());

        // --------------------------------------------------------------
        // Failure start (session lookup returns null)
        // --------------------------------------------------------------
        TestSMTPAppender failureAppender = new TestSMTPAppender();
        failureAppender.setSessionViaJNDI(false);                     // use properties
        failureAppender.setSessionProps(null);                         // force null session
        failureAppender.setSubject("Test subject");
        failureAppender.setSubjectLayoutMock(Mockito.mock(Layout.class));

        failureAppender.start();

        // appender must not be started
        assertFalse("Appender should NOT be started when session is null", failureAppender.isStarted());

        // an error message must have been recorded
        assertNotNull("Error message should be recorded when session is null", failureAppender.getErrorMessage());
        assertTrue("Error message should mention Session", failureAppender.getErrorMessage().contains("Session"));
    }
}
