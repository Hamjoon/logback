package ch.qos.logback.core.net;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import javax.mail.Session;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_start_1_SBDTest {

    /**
     * Verify that {@link SMTPAppenderBase#start()} correctly
     * <ul>
     *   <li>creates a {@link ch.qos.logback.core.spi.CyclicBufferTracker} when none exists,</li>
     *   <li>obtains a {@link javax.mail.Session} (via the non‑JNDI path in this test),</li>
     *   <li>creates the subject layout, and</li>
     *   <li>marks the appender as started.</li>
     * </ul>
     */
    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a concrete instance of the abstract SMTPAppenderBase.
        // -----------------------------------------------------------------
        class TestSMTPAppender extends SMTPAppenderBase<Object> {
            // No additional behaviour – we will stub the protected methods
            // via a Mockito spy.
        }

        TestSMTPAppender appender = new TestSMTPAppender();

        // -----------------------------------------------------------------
        // 2. Minimal required configuration.
        // -----------------------------------------------------------------
        appender.setContext(new ContextBase());          // required by AppenderBase
        appender.setSubject("Test Subject");            // sets the internal subjectStr
        appender.setSessionViaJNDI(false);              // force the non‑JNDI path

        // -----------------------------------------------------------------
        // 3. Prepare collaborators that will be returned from the protected
        //    methods invoked by start().
        // -----------------------------------------------------------------
        Session mockSession = Mockito.mock(Session.class);
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        // -----------------------------------------------------------------
        // 4. Spy on the appender so we can stub the protected methods.
        // -----------------------------------------------------------------
        TestSMTPAppender spy = Mockito.spy(appender);
        Mockito.doReturn(mockSession).when(spy).buildSessionFromProperties();
        Mockito.doReturn(mockLayout).when(spy).makeSubjectLayout("Test Subject");

        // -----------------------------------------------------------------
        // 5. Invoke the method under test.
        // -----------------------------------------------------------------
        spy.start();

        // -----------------------------------------------------------------
        // 6. Assertions – use reflection to read the protected fields.
        // -----------------------------------------------------------------
        // a) The appender must be marked as started.
        assertTrue("Appender should be started", spy.isStarted());

        // b) A CyclicBufferTracker must have been created.
        Field cbTrackerField = SMTPAppenderBase.class.getDeclaredField("cbTracker");
        cbTrackerField.setAccessible(true);
        Object cbTracker = cbTrackerField.get(spy);
        assertNotNull("CyclicBufferTracker should be non‑null after start()", cbTracker);

        // c) The session field must contain the mock session we supplied.
        Field sessionField = SMTPAppenderBase.class.getDeclaredField("session");
        sessionField.setAccessible(true);
        Object session = sessionField.get(spy);
        assertSame("Session should be the one returned by buildSessionFromProperties()", mockSession, session);

        // d) The subjectLayout field must contain the mock layout we supplied.
        Field subjectLayoutField = SMTPAppenderBase.class.getDeclaredField("subjectLayout");
        subjectLayoutField.setAccessible(true);
        Object subjectLayout = subjectLayoutField.get(spy);
        assertSame("Subject layout should be the one returned by makeSubjectLayout()", mockLayout, subjectLayout);
    }
}
