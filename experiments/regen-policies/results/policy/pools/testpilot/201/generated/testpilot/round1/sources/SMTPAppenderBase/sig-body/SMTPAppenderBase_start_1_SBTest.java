package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import org.mockito.Mockito;

import javax.mail.Session;

/**
 * Tests for {@link SMTPAppenderBase#start()}.
 */
public class SMTPAppenderBase_start_1_SBTest {

    /**
     * Verifies that {@code start()} correctly initialises the cyclic buffer tracker,
     * obtains a mail {@link Session}, creates the subject layout and marks the appender
     * as started. It also checks the error path when a {@code Session} cannot be obtained.
     */
    @Test
    public void testStart() {
        // ---------- successful start (session obtained via properties) ----------
        // Mocks
        Session mockSession = Mockito.mock(Session.class);
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);

        // Concrete test appender
        TestSMTPAppender appenderSuccess = new TestSMTPAppender();
        appenderSuccess.sessionViaJNDI = false;          // use buildSessionFromProperties()
        appenderSuccess.mockSession = mockSession;      // will be returned by buildSessionFromProperties()
        appenderSuccess.mockLayout = mockLayout;        // will be returned by makeSubjectLayout()
        appenderSuccess.subjectStr = "Test subject";

        // Preconditions
        assertNull("cbTracker should be null before start()", appenderSuccess.cbTracker);
        assertFalse("Appender should not be started before start()", appenderSuccess.isStarted());

        // Invoke start()
        appenderSuccess.start();

        // Assertions for the successful path
        assertTrue("Appender must be marked as started", appenderSuccess.isStarted());
        assertNotNull("cbTracker must be created", appenderSuccess.cbTracker);
        assertSame("Session must be the one returned by buildSessionFromProperties()", mockSession,
                appenderSuccess.session);
        assertSame("Subject layout must be the one returned by makeSubjectLayout()", mockLayout,
                appenderSuccess.subjectLayout);
        assertNull("No error should have been recorded", appenderSuccess.errorMessage);

        // ---------- failure start (no session can be obtained) ----------
        TestSMTPAppender appenderFailure = new TestSMTPAppender();
        appenderFailure.sessionViaJNDI = false;   // still use buildSessionFromProperties()
        appenderFailure.mockSession = null;       // simulate failure to obtain a Session
        appenderFailure.mockLayout = mockLayout; // layout is irrelevant here
        appenderFailure.subjectStr = "Test subject";

        // Invoke start()
        appenderFailure.start();

        // Assertions for the failure path
        assertFalse("Appender must not be started when session is null", appenderFailure.isStarted());
        assertNull("cbTracker should remain null when start aborts", appenderFailure.cbTracker);
        assertNull("Session must be null on failure", appenderFailure.session);
        assertNotNull("An error message must be recorded", appenderFailure.errorMessage);
        assertThat(appenderFailure.errorMessage,
                containsString("Failed to obtain javax.mail.Session"));
    }

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} that allows us to inject
     * mocks and capture calls to {@code addError}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {
        // injected test data
        Session mockSession;
        Layout<String> mockLayout;

        // capture of the last error message
        String errorMessage;

        @Override
        protected void addError(String msg) {
            this.errorMessage = msg;
        }

        @Override
        protected Session lookupSessionInJNDI() {
            // Return the mock only when JNDI lookup is requested.
            return sessionViaJNDI ? mockSession : null;
        }

        @Override
        protected Session buildSessionFromProperties() {
            // Return the mock only when property‑based construction is requested.
            return sessionViaJNDI ? null : mockSession;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // Return the injected layout (or null if not set).
            return mockLayout;
        }
    }
}
