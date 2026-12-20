package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;

import javax.mail.Session;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_start_1_SBDTest {

    /**
     * A concrete subclass of {@link SMTPAppenderBase} that allows us to
     * control the behaviour of the protected methods and to expose internal
     * state for assertions.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // control flags for the overridden methods
        boolean returnNullSession = false;
        Session mockSession = null;

        // captured error messages
        private final List<String> errorMessages = new ArrayList<>();

        // expose internal fields for the test
        CyclicBufferTracker<Object> getCbTracker() {
            return this.cbTracker;
        }

        Layout<Object> getSubjectLayout() {
            return this.subjectLayout;
        }

        Session getSession() {
            return this.session;
        }

        List<String> getErrorMessages() {
            return this.errorMessages;
        }

        @Override
        protected Session lookupSessionInJNDI() {
            return returnNullSession ? null : mockSession;
        }

        @Override
        protected Session buildSessionFromProperties() {
            return returnNullSession ? null : mockSession;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String pattern) {
            // a very small Layout implementation that simply returns the pattern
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
                public String getContentType() {
                    return "text/plain";
                }
            };
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // identical simple implementation for the “to” address layout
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
                public String getContentType() {
                    return "text/plain";
                }
            };
        }

        @Override
        public void addError(String msg) {
            // capture the error instead of delegating to the real status manager
            errorMessages.add(msg);
        }

        @Override
        public void start() {
            super.start(); // invoke the method under test
        }
    }

    /**
     * Helper that sets a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testStart() throws Exception {
        // ---------- Successful start scenario ----------
        TestSMTPAppender appenderSuccess = new TestSMTPAppender();

        // initially no tracker
        assertNull(appenderSuccess.getCbTracker());

        // configure the appender via reflection (the fields are private in the base class)
        setField(appenderSuccess, "sessionViaJNDI", false);               // use buildSessionFromProperties()
        setField(appenderSuccess, "subjectStr", "Test Subject %msg");    // any non‑null pattern
        appenderSuccess.mockSession = Session.getDefaultInstance(new Properties(), null);
        appenderSuccess.returnNullSession = false;           // ensure a session is returned

        // invoke start()
        appenderSuccess.start();

        // verify that a CyclicBufferTracker was created
        assertNotNull("cbTracker should be instantiated", appenderSuccess.getCbTracker());

        // verify that a subject layout was created
        assertNotNull("subjectLayout should be instantiated", appenderSuccess.getSubjectLayout());

        // verify that the session was obtained and stored
        assertNotNull("session should be set", appenderSuccess.getSession());

        // verify that the appender reports as started
        assertTrue("appender should be started", appenderSuccess.isStarted());

        // no errors should have been recorded
        assertTrue("no error messages expected", appenderSuccess.getErrorMessages().isEmpty());

        // ---------- Failure start scenario (null session) ----------
        TestSMTPAppender appenderFail = new TestSMTPAppender();
        setField(appenderFail, "sessionViaJNDI", false);
        setField(appenderFail, "subjectStr", "Another Subject");
        appenderFail.returnNullSession = true;   // force a null session

        // invoke start()
        appenderFail.start();

        // the appender must not be started
        assertFalse("appender should not be started when session is null", appenderFail.isStarted());

        // an appropriate error message must have been recorded
        assertFalse("error messages should be recorded", appenderFail.getErrorMessages().isEmpty());
        assertTrue("error message should mention failed session acquisition",
                appenderFail.getErrorMessages().stream()
                        .anyMatch(msg -> msg.contains("Failed to obtain javax.mail.Session")));

        // cbTracker should still be created even though start failed (as per the implementation order)
        assertNotNull("cbTracker should still be instantiated even on failure", appenderFail.getCbTracker());
    }
}
