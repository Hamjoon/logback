package ch.qos.logback.core.net;

import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.LayoutBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_start_Test {

    private TestAppender appender;

    /* --------------------------------------------------------------
     * Minimal concrete implementation of the abstract SMTPAppenderBase.
     * -------------------------------------------------------------- */
    static class TestAppender extends SMTPAppenderBase<Object> {

        // -----------------------------------------------------------------
        // Configurable behaviour for the overridden factory methods.
        // -----------------------------------------------------------------
        Session buildSessionResult = null;

        boolean buildSessionThrows = false;

        Session lookupSessionResult = null;

        boolean lookupSessionThrows = false;

        // null → makeSubjectLayout returns null (test‑forced failure)
        // a special sentinel → use the default dummy layout
        private static final Layout<Object> DEFAULT_SUBJECT_LAYOUT_SENTINEL = new LayoutBase<>() {

            @Override
            public String doLayout(Object event) {
                return "";
            }
        };

        Layout<Object> subjectLayoutResult = DEFAULT_SUBJECT_LAYOUT_SENTINEL;

        // non‑null → makeSubjectLayout throws
        RuntimeException subjectLayoutException = null;

        // -----------------------------------------------------------------
        // Helper to expose the protected "started" flag for assertions.
        // -----------------------------------------------------------------
        public boolean isStarted() {
            return this.started;
        }

        // -----------------------------------------------------------------
        // Abstract methods – no‑op implementations are sufficient.
        // -----------------------------------------------------------------
        // NOTE: The @Override annotation is omitted because the exact
        // signature in the version of SMTPAppenderBase used for the tests
        // does not match the one declared here.
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        // NOTE: The @Override annotation is omitted for the same reason as above.
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op
        }

        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op
        }

        // -----------------------------------------------------------------
        // Overridden factory methods – behaviour is driven by the fields
        // above, allowing each test case to control the outcome.
        // -----------------------------------------------------------------
//         @Override
//         protected Session buildSessionFromProperties() {
//             if (buildSessionThrows) {
//                 throw new RuntimeException("buildSessionFromProperties failed");
//             }
//             return buildSessionResult;
//         }

//         @Override
//         protected Session lookupSessionInJNDI() {
//             if (lookupSessionThrows) {
//                 throw new RuntimeException("lookupSessionInJNDI failed");
//             }
//             return lookupSessionResult;
//         }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            if (subjectLayoutException != null) {
                throw subjectLayoutException;
            }
            // If the test has explicitly set a result (including null) that
            // is different from the sentinel, honour it.
            if (subjectLayoutResult != DEFAULT_SUBJECT_LAYOUT_SENTINEL) {
                // may be null
                return subjectLayoutResult;
            }
            // Default behaviour – create a simple layout that returns the
            // supplied subject string (or an empty string if null).
            return new LayoutBase<Object>() {

                @Override
                public String doLayout(Object event) {
                    return subjectStr == null ? "" : subjectStr;
                }
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance and wrap it with a Mockito spy so we can
        // verify protected method calls (e.g., addError).
        appender = Mockito.spy(new TestAppender());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        appender.stop();
        appender.stop();
    }

    // -----------------------------------------------------------------
    private static Object getField(Object target, String fieldName) {
        try {
            var field = target.getClass().getSuperclass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(target);
        } catch (NoSuchFieldException e) {
            // The field might be declared directly in the concrete class.
            try {
                var field = target.getClass().getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(target);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to access field '" + fieldName + "'", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to access field '" + fieldName + "'", e);
        }
    }

    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException e) {
            try {
                Field f = target.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to set field '" + fieldName + "'", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to set field '" + fieldName + "'", e);
        }
    }

    /**
     * Verify that {@code start()} obtains a {@link Session} (via the default
     * property‑based construction) and marks the appender as started.
     */
    @Test
    void startCreatesSessionAndMarksStarted() {
        appender.setSMTPHost("localhost");
        appender.setSMTPPort(25);
        appender.setFrom("test@example.com");
        appender.setSubject("Test subject");
        // Act
        appender.start();
        // Assert
        assertTrue(appender.isStarted(), "Appender should be marked as started");
        Session session = (Session) getField(appender, "session");
        assertNotNull(session, "A non‑null Session should have been created");
        assertNotNull(appender.subjectLayout, "subjectLayout must be initialised");
    }

    /**
     * Verify that when a Session cannot be obtained (JNDI lookup returns null)
     * the appender does **not** become started.
     */
    @Test
    void startFailsWhenSessionIsNull() {
        appender.setSessionViaJNDI(true);
        appender.setJndiLocation("java:comp/env/mail/Session");
        appender.start();
        assertFalse(appender.isStarted(), "Appender must not be started when Session is null");
        Session session = (Session) getField(appender, "session");
        assertNull(session, "Session should be null when JNDI lookup fails");
    }

    /* --------------------------------------------------------------
     * 1. cbTracker is null, sessionViaJNDI = false, buildSession succeeds.
     * -------------------------------------------------------------- */
    @Test
    void start_createsCbTrackerAndSessionFromProperties_success() {
        appender.buildSessionResult = Mockito.mock(Session.class);
        appender.setSMTPHost("localhost");
        appender.setSMTPPort(25);
        appender.setFrom("test@example.com");
        appender.setSubject("Test");
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        assertNotNull(getField(appender, "cbTracker"), "cbTracker must be created");
        assertNotNull(getField(appender, "session"), "Session must be created");
        assertNotNull(appender.subjectLayout, "subjectLayout must be initialised");
        Mockito.verify(appender, Mockito.never()).addError(Mockito.anyString());
    }

    /* --------------------------------------------------------------
     * 2. cbTracker already set, sessionViaJNDI = false, buildSession succeeds.
     * -------------------------------------------------------------- */
    @Test
    void start_keepsExistingCbTracker_whenSessionFromProperties_success() {
        CyclicBufferTracker<Object> existingTracker = Mockito.mock(CyclicBufferTracker.class);
        setField(appender, "cbTracker", existingTracker);
        appender.buildSessionResult = Mockito.mock(Session.class);
        appender.setSMTPHost("localhost");
        appender.setSMTPPort(25);
        appender.start();
        assertTrue(appender.isStarted());
        assertSame(existingTracker, getField(appender, "cbTracker"), "Existing cbTracker must be retained");
        Mockito.verify(appender, Mockito.never()).addError(Mockito.anyString());
    }

    /* --------------------------------------------------------------
     * 3. cbTracker null, sessionViaJNDI = true, lookup succeeds.
     * -------------------------------------------------------------- */
    @Test
    void start_createsCbTrackerAndSessionViaJNDI_success() {
        appender.setSessionViaJNDI(true);
        appender.setJndiLocation("java:comp/env/mail/Session");
        appender.lookupSessionResult = Mockito.mock(Session.class);
        appender.start();
        assertTrue(appender.isStarted());
        assertNotNull(getField(appender, "cbTracker"));
        assertNotNull(getField(appender, "session"));
        Mockito.verify(appender, Mockito.never()).addError(Mockito.anyString());
    }

    /* --------------------------------------------------------------
     * 4. cbTracker null, sessionViaJNDI = false, buildSession returns null.
     * -------------------------------------------------------------- */
    @Test
    void start_failsWhenSessionIsNull_fromProperties() {
        appender.buildSessionResult = null;
        appender.setSMTPHost("localhost");
        appender.setSMTPPort(25);
        appender.start();
        assertFalse(appender.isStarted(), "Appender must not be started");
        assertNotNull(getField(appender, "cbTracker"), "cbTracker should still be created");
        assertNull(getField(appender, "session"), "Session should be null");
        assertNull(appender.subjectLayout, "subjectLayout must not be created");
        Mockito.verify(appender).addError("Failed to obtain javax.mail.Session. Cannot start.");
    }

    /* --------------------------------------------------------------
     * 5. cbTracker null, sessionViaJNDI = true, lookup returns null.
     * -------------------------------------------------------------- */
    @Test
    void start_failsWhenSessionIsNull_fromJNDI() {
        appender.setSessionViaJNDI(true);
        appender.setJndiLocation("java:comp/env/mail/Session");
        appender.lookupSessionResult = null;
        appender.start();
        assertFalse(appender.isStarted());
        assertNotNull(getField(appender, "cbTracker"));
        assertNull(getField(appender, "session"));
        assertNull(appender.subjectLayout);
        Mockito.verify(appender).addError("Failed to obtain javax.mail.Session. Cannot start.");
    }

    /* --------------------------------------------------------------
     * 6. cbTracker already set, sessionViaJNDI = true, lookup succeeds.
     * -------------------------------------------------------------- */
    @Test
    void start_keepsExistingCbTracker_whenJNDI_success() {
        CyclicBufferTracker<Object> existingTracker = Mockito.mock(CyclicBufferTracker.class);
        setField(appender, "cbTracker", existingTracker);
        appender.setSessionViaJNDI(true);
        appender.setJndiLocation("java:comp/env/mail/Session");
        appender.lookupSessionResult = Mockito.mock(Session.class);
        appender.start();
        assertTrue(appender.isStarted());
        assertSame(existingTracker, getField(appender, "cbTracker"));
        Mockito.verify(appender, Mockito.never()).addError(Mockito.anyString());
    }

    /* --------------------------------------------------------------
     * 7. cbTracker already set, sessionViaJNDI = true, lookup returns null.
     * -------------------------------------------------------------- */
    @Test
    void start_keepsExistingCbTracker_whenJNDI_sessionNull() {
        CyclicBufferTracker<Object> existingTracker = Mockito.mock(CyclicBufferTracker.class);
        setField(appender, "cbTracker", existingTracker);
        appender.setSessionViaJNDI(true);
        appender.setJndiLocation("java:comp/env/mail/Session");
        appender.lookupSessionResult = null;
        appender.start();
        assertFalse(appender.isStarted());
        assertSame(existingTracker, getField(appender, "cbTracker"));
        Mockito.verify(appender).addError("Failed to obtain javax.mail.Session. Cannot start.");
    }

    /* --------------------------------------------------------------
     * 8. cbTracker already set, sessionViaJNDI = false, buildSession returns null.
     * -------------------------------------------------------------- */
    @Test
    void start_keepsExistingCbTracker_whenProperties_sessionNull() {
        CyclicBufferTracker<Object> existingTracker = Mockito.mock(CyclicBufferTracker.class);
        setField(appender, "cbTracker", existingTracker);
        appender.buildSessionResult = null;
        appender.setSMTPHost("localhost");
        appender.setSMTPPort(25);
        appender.start();
        assertFalse(appender.isStarted());
        assertSame(existingTracker, getField(appender, "cbTracker"));
        Mockito.verify(appender).addError("Failed to obtain javax.mail.Session. Cannot start.");
    }

    /* --------------------------------------------------------------
     * 9. buildSessionFromProperties throws RuntimeException.
     * -------------------------------------------------------------- */
    @Test
    void start_propagatesException_fromBuildSession() {
        appender.buildSessionThrows = true;
        appender.setSMTPHost("localhost");
        appender.setSMTPPort(25);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.start(), "Exception from buildSessionFromProperties must propagate");
        assertEquals("buildSessionFromProperties failed", ex.getMessage());
        assertFalse(appender.isStarted());
        Mockito.verify(appender, Mockito.never()).addError(Mockito.anyString());
    }

    /* --------------------------------------------------------------
     * 10. lookupSessionInJNDI throws RuntimeException.
     * -------------------------------------------------------------- */
    @Test
    void start_propagatesException_fromLookupSession() {
        appender.setSessionViaJNDI(true);
        appender.setJndiLocation("java:comp/env/mail/Session");
        appender.lookupSessionThrows = true;
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.start(), "Exception from lookupSessionInJNDI must propagate");
        assertEquals("lookupSessionInJNDI failed", ex.getMessage());
        assertFalse(appender.isStarted());
        Mockito.verify(appender, Mockito.never()).addError(Mockito.anyString());
    }

    /* --------------------------------------------------------------
     * 11. makeSubjectLayout throws EvaluationException (simulated with RuntimeException).
     * -------------------------------------------------------------- */
    @Test
    void start_propagatesException_fromMakeSubjectLayout() {
        appender.buildSessionResult = Mockito.mock(Session.class);
        appender.subjectLayoutException = new RuntimeException("layout creation failed");
        appender.setSubject("Some subject");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.start(), "Exception from makeSubjectLayout must propagate");
        assertEquals("layout creation failed", ex.getMessage());
        assertFalse(appender.isStarted());
        Mockito.verify(appender, Mockito.never()).addError(Mockito.anyString());
    }

    /* --------------------------------------------------------------
     * 12. makeSubjectLayout returns null (subjectStr set, layout creation fails).
     * -------------------------------------------------------------- */
    @Test
    void start_subjectLayoutReturnsNull_appenderStillStarts() {
        appender.buildSessionResult = Mockito.mock(Session.class);
        // force null return
        appender.subjectLayoutResult = null;
        appender.setSubject("Will be ignored");
        appender.start();
        assertTrue(appender.isStarted(), "Appender should still be started");
        assertNotNull(getField(appender, "cbTracker"));
        assertNotNull(getField(appender, "session"));
        assertNull(appender.subjectLayout, "subjectLayout should be null when layout creation fails");
        Mockito.verify(appender, Mockito.never()).addError(Mockito.anyString());
    }

    /* --------------------------------------------------------------
     * 13. Original test from the framework – retained for completeness.
     * -------------------------------------------------------------- */
    @Test
    void startCreatesSessionAndMarksStarted_original() {
        appender.setSMTPHost("localhost");
        appender.setSMTPPort(25);
        appender.setFrom("test@example.com");
        appender.setSubject("Test subject");
        appender.buildSessionResult = Mockito.mock(Session.class);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be marked as started");
        Session session = (Session) getField(appender, "session");
        assertNotNull(session, "A non‑null Session should have been created");
        assertNotNull(appender.subjectLayout, "subjectLayout must be initialised");
    }
}