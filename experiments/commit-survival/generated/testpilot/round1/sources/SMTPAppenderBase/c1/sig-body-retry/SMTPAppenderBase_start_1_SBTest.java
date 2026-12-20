package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import jakarta.mail.Session;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SMTPAppenderBase_start_1_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that lets the test
     * control the {@link Session} returned by the abstract factory methods.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        /** When {@code true} the session‑producing methods will return {@code null}. */
        boolean returnNullSession = false;

        @Override
        protected Layout<Object> makeSubjectLayout(String pattern) {
            // Very simple layout that just returns the supplied pattern.
            return new Layout<Object>() {
                @Override
                public String doLayout(Object event) {
                    return pattern;
                }

                @Override
                public void start() {
                }

                @Override
                public void stop() {
                }

                @Override
                public boolean isStarted() {
                    return true;
                }

                @Override
                public void setContext(ch.qos.logback.core.Context context) {
                }

                @Override
                public ch.qos.logback.core.Context getContext() {
                    return null;
                }

                @Override
                public void addStatus(ch.qos.logback.core.status.Status status) {
                }

                @Override
                public void addInfo(String msg) {
                }

                @Override
                public void addInfo(String msg, Throwable ex) {
                }

                @Override
                public void addWarn(String msg) {
                }

                @Override
                public void addWarn(String msg, Throwable ex) {
                }

                @Override
                public void addError(String msg) {
                }

                @Override
                public void addError(String msg, Throwable ex) {
                }

                @Override
                public String getContentType() {
                    // The content type is not relevant for the test.
                    return "text/plain";
                }
            };
        }

        /**
         * The newer Logback versions also require this method to be implemented.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Re‑use the same simple layout implementation.
            return makeSubjectLayout(pattern);
        }

        @Override
        protected Session buildSessionFromProperties() {
            return returnNullSession ? null : Mockito.mock(Session.class);
        }

        @Override
        protected Session lookupSessionInJNDI() {
            return returnNullSession ? null : Mockito.mock(Session.class);
        }

        // The abstract class also expects a concrete implementation of {@code append},
        // but it is never called in this test.
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }
    }

    @Test
    public void testStart() {
        // -------------------------------------------------
        // Successful start (session obtained, started flag set)
        // -------------------------------------------------
        TestSMTPAppender appSuccess = new TestSMTPAppender();

        // ensure we start with a clean state
        assertNull(appSuccess.cbTracker);
        assertFalse(appSuccess.isStarted());

        // configure the appender via its public setters
        appSuccess.setSessionViaJNDI(false);          // use buildSessionFromProperties()
        appSuccess.setSubject("Test Subject");

        // invoke start()
        appSuccess.start();

        // verify that the cyclic buffer tracker was created
        assertNotNull("cbTracker should be initialised", appSuccess.cbTracker);
        assertTrue("cbTracker should be an instance of CyclicBufferTracker",
                appSuccess.cbTracker instanceof CyclicBufferTracker);

        // verify that a non‑null session was obtained
        assertNotNull("session should have been created", appSuccess.session);

        // verify that the subject layout was created from the supplied pattern
        assertNotNull("subjectLayout should be initialised", appSuccess.subjectLayout);
        assertEquals("Test Subject", appSuccess.subjectLayout.doLayout(new Object()));

        // finally, the appender must be marked as started
        assertTrue("Appender should be started", appSuccess.isStarted());

        // -------------------------------------------------
        // Failure start (session lookup returns null)
        // -------------------------------------------------
        TestSMTPAppender appFailure = new TestSMTPAppender();
        appFailure.setSessionViaJNDI(true);   // force lookupSessionInJNDI()
        appFailure.returnNullSession = true; // make the lookup return null
        appFailure.setSubject("Ignored");

        // pre‑condition checks
        assertNull(appFailure.cbTracker);
        assertFalse(appFailure.isStarted());

        // invoke start()
        appFailure.start();

        // cbTracker is still created (it happens before the session check)
        assertNotNull("cbTracker should still be initialised even on failure", appFailure.cbTracker);

        // session must be null and the appender must not be started
        assertNull("session should be null when lookup fails", appFailure.session);
        assertFalse("Appender must not be started when session is null", appFailure.isStarted());
    }
}
