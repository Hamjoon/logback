package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import org.mockito.Mockito;

import jakarta.mail.Session;

import static org.junit.Assert.*;

public class SMTPAppenderBase_start_1_SBTest {

    /**
     * Concrete implementation of {@link SMTPAppenderBase} that allows us to
     * control the mail {@link Session} creation and the subject layout.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        private final Session sessionToReturn;
        private final boolean sessionViaJndiFlag;

        TestSMTPAppender(Session sessionToReturn, boolean sessionViaJndiFlag) {
            this.sessionToReturn = sessionToReturn;
            this.sessionViaJndiFlag = sessionViaJndiFlag;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String pattern) {
            // Very simple layout that just returns the pattern string.
            return new LayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return pattern;
                }
            };
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // For the purpose of this test the "To" layout can behave like the subject layout.
            return new LayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return pattern;
                }
            };
        }

        @Override
        protected Session lookupSessionInJNDI() {
            // Not used in this test – return the pre‑configured session.
            return sessionToReturn;
        }

        @Override
        protected Session buildSessionFromProperties() {
            // Return the pre‑configured session (may be null to simulate failure).
            return sessionToReturn;
        }

        @Override
        public boolean isSessionViaJNDI() {
            // Expose the flag so the base class uses the correct branch.
            return sessionViaJndiFlag;
        }
    }

    @Test
    public void testStart() {
        // ------------------------------------------------------------
        // Scenario 1: a valid Session is obtained – start should succeed.
        // ------------------------------------------------------------
        Session mockSession = Mockito.mock(Session.class);
        TestSMTPAppender appenderSuccess = new TestSMTPAppender(mockSession, false);
        appenderSuccess.setSubject("Test Subject");

        // Spy to be able to verify that addError is NOT called.
        TestSMTPAppender spySuccess = Mockito.spy(appenderSuccess);
        spySuccess.start();

        // Verify normal start behaviour.
        assertTrue("Appender should be marked as started", spySuccess.isStarted());
        assertNotNull("CyclicBufferTracker must be created", spySuccess.getCyclicBufferTracker());
        assertNotNull("Subject layout must be created", spySuccess.getSubjectLayout());
        Mockito.verify(spySuccess, Mockito.never()).addError(Mockito.anyString());

        // ------------------------------------------------------------
        // Scenario 2: Session creation fails (null) – start must log error.
        // ------------------------------------------------------------
        TestSMTPAppender appenderFailure = new TestSMTPAppender(null, false);
        appenderFailure.setSubject("Test Subject");

        TestSMTPAppender spyFailure = Mockito.spy(appenderFailure);
        spyFailure.start();

        // Verify that start failed and an error was recorded.
        assertFalse("Appender must NOT be marked as started when session is null", spyFailure.isStarted());
        assertNull("CyclicBufferTracker should remain null when start aborts", spyFailure.getCyclicBufferTracker());
        assertNull("Subject layout should remain null when start aborts", spyFailure.getSubjectLayout());
        Mockito.verify(spyFailure, Mockito.times(1))
                .addError(Mockito.contains("Failed to obtain jakarta.mail.Session"));
    }
}
