package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.mail.Session;

/**
 * Tests for {@link SMTPAppenderBase#start()}.
 */
public class SMTPAppenderBase_start_1_SBDTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} that
     * exposes the protected state for verification.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        // expose protected fields via getters for the test
        CyclicBufferTracker<String> getCbTracker() {
            return this.cbTracker;
        }

        Object getSessionObject() {
            return this.session;
        }

        Layout<String> getSubjectLayout() {
            return this.subjectLayout;
        }

        // -----------------------------------------------------------------
        // Abstract method implementations – they are not exercised by the
        // start() method, so we keep them simple.
        // -----------------------------------------------------------------
        @Override
        protected Layout<String> makeSubjectLayout(String pattern) {
            // Return a dummy layout that simply returns the pattern as the
            // formatted subject.
            Layout<String> layout = Mockito.mock(Layout.class);
            Mockito.when(layout.doLayout(Mockito.anyString())).thenReturn(pattern);
            return layout;
        }

        @Override
        protected Layout<String> makeNewToPatternLayout(String pattern) {
            // Return a dummy layout – not used in this test.
            Layout<String> layout = Mockito.mock(Layout.class);
            Mockito.when(layout.doLayout(Mockito.anyString())).thenReturn(pattern);
            return layout;
        }

        @Override
        protected Session buildSessionFromProperties() {
            // Return a mock Session to simulate a successful configuration.
            return Mockito.mock(Session.class);
        }

        @Override
        protected Session lookupSessionInJNDI() {
            // Not used in this test (sessionViaJNDI = false), but must be
            // provided.
            return null;
        }

        @Override
        protected void sendBuffer(CyclicBuffer<String> cb) {
            // No‑op – not relevant for start().
        }
    }

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // Arrange – create the appender and configure it for the normal path.
        // -----------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();

        // The appender should build a Session from properties (not JNDI).
        appender.setSessionViaJNDI(false);
        // Provide a subject pattern so that makeSubjectLayout() is exercised.
        appender.setSubject("Test‑Subject‑Pattern");

        // Ensure the cyclic buffer tracker is initially null to verify lazy
        // creation inside start().
        assertNull("cbTracker must be null before start()", appender.getCbTracker());

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        appender.start();

        // -----------------------------------------------------------------
        // Assert – verify the side‑effects of start().
        // -----------------------------------------------------------------
        // 1. The appender must be marked as started.
        assertTrue("Appender should be started", appender.isStarted());

        // 2. A CyclicBufferTracker must have been created.
        assertNotNull("CyclicBufferTracker should be created", appender.getCbTracker());

        // 3. A Session must have been obtained (non‑null).
        assertNotNull("Session should be non‑null", appender.getSessionObject());

        // 4. The subject layout must be created.
        assertNotNull("Subject layout should be created", appender.getSubjectLayout());

        // 5. No error should have been recorded.  AppenderBase stores errors in
        //    its StatusManager; we can verify that the internal error count is
        //    zero by checking that the appender's status list is empty.
        //    (StatusManager is protected; we use reflection to inspect it.)
        try {
            java.lang.reflect.Field statusManagerField = AppenderBase.class
                    .getDeclaredField("statusManager");
            statusManagerField.setAccessible(true);
            Object statusManager = statusManagerField.get(appender);
            java.lang.reflect.Method getCopyOfStatusList = statusManager.getClass()
                    .getMethod("getCopyOfStatusList");
            @SuppressWarnings("unchecked")
            java.util.List<ch.qos.logback.core.status.Status> statusList =
                    (java.util.List<ch.qos.logback.core.status.Status>) getCopyOfStatusList.invoke(statusManager);
            assertTrue("No errors should have been added", statusList.isEmpty());
        } catch (Exception e) {
            fail("Reflection on StatusManager failed: " + e);
        }
    }
}
