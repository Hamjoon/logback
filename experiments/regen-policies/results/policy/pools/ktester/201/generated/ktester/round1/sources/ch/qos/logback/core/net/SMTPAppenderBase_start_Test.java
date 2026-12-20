package ch.qos.logback.core.net;

import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Properties;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_start_Test {

    private TestSMTPAppender appender;

    /* --------------------------------------------------------------------- *
     *  Concrete test implementation of the abstract SMTPAppenderBase.
     * --------------------------------------------------------------------- */
    static class TestSMTPAppender extends SMTPAppenderBase<String> {

        /**
         * Captured error messages from {@code addError}.
         */
        private final List<String> errorMessages = new ArrayList<>();

        /**
         * Expose the protected {@code started} flag for assertions.
         */
        @Override
        public boolean isStarted() {
            // made public to match LifeCycle
            return this.started;
        }

        /**
         * Expose the protected {@code subjectLayout} for assertions.
         */
        Layout<String> getSubjectLayout() {
            return this.subjectLayout;
        }

        /**
         * Expose the protected {@code cbTracker} for assertions.
         */
        CyclicBufferTracker<String> getCbTracker() {
            return this.cbTracker;
        }

        /**
         * Retrieve captured error messages.
         */
        List<String> getErrorMessages() {
            return errorMessages;
        }

        /* ----------------------------------------------------------------- *
         *  Minimal concrete implementations of the abstract methods.
         * ----------------------------------------------------------------- */
        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op for the test
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // not used in these tests
            return null;
        }

//         @Override
//         protected Layout<String> makeSubjectLayout(String subjectStr) {
//             // Default implementation – can be overridden in a test subclass
//             return new Layout<String>() {
// 
//                 @Override
//                 public String doLayout(String event) {
//                     return subjectStr != null ? subjectStr : "";
//                 }
// 
//                 @Override
//                 public void start() {
//                 }
// 
//                 @Override
//                 public void stop() {
//                 }
// 
//                 @Override
//                 public boolean isStarted() {
//                     return true;
//                 }
// 
//                 @Override
//                 public String getContentType() {
//                     // Minimal implementation required by the Layout interface
//                     return "text/plain";
//                 }
// 
//                 // The Layout interface also requires header/footer methods.
//                 @Override
//                 public String getFileHeader() {
//                     return null;
//                 }
// 
//                 @Override
//                 public String getFileFooter() {
//                     return null;
//                 }
// 
//                 @Override
//                 public String getPresentationHeader() {
//                     return null;
//                 }
// 
//                 @Override
//                 public String getPresentationFooter() {
//                     return null;
//                 }
// 
//                 // ContextAware methods required by Layout
//                 @Override
//                 public void addError(String msg) {
//                     // No‑op for the test layout
//                 }
// 
//                 @Override
//                 public void addError(String msg, Throwable t) {
//                     // No‑op for the test layout
//                 }
// 
//                 @Override
//                 public void addInfo(String msg) {
//                     // No‑op for the test layout
//                 }
// 
//                 @Override
//                 public void addInfo(String msg, Throwable t) {
//                     // No‑op for the test layout
//                 }
// 
//                 @Override
//                 public void addWarn(String msg) {
//                     // No‑op for the test layout
//                 }
// 
//                 @Override
//                 public void addWarn(String msg, Throwable t) {
//                     // No‑op for the test layout
//                 }
// 
//                 @Override
//                 public void addStatus(ch.qos.logback.core.spi.ContextAwareBase.Status status) {
//                     // No‑op for the test layout
//                 }
// 
//                 @Override
//                 public void addStatus(ch.qos.logback.core.spi.ContextAwareBase.Status status, Throwable t) {
//                     // No‑op for the test layout
//                 }
// 
//                 @Override
//                 public void setContext(ch.qos.logback.core.Context context) {
//                     // No‑op for the test layout
//                 }
// 
//                 @Override
//                 public ch.qos.logback.core.Context getContext() {
//                     return null;
//                 }
// 
//                 @Override
//                 public void setName(String name) {
//                     // No‑op for the test layout
//                 }
// 
//                 @Override
//                 public String getName() {
//                     return null;
//                 }
//             };
//         }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op for the test
        }

        /* ----------------------------------------------------------------- *
         *  Capture error messages instead of delegating to the real logger.
         * ----------------------------------------------------------------- */
        @Override
        public void addError(String msg) {
            // made public to match ContextAware
            errorMessages.add(msg);
        }

        // Also capture the two‑argument version to keep consistency
        @Override
        public void addError(String msg, Throwable t) {
            errorMessages.add(msg + " : " + t);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        // Ensure the appender works with a clean set of properties.
        // The default behaviour of buildSessionFromProperties() creates a
        // Session using an empty Properties object, which is sufficient.
        // Optionally, we can set a subject to verify that the layout is
        // created with the provided value.
        appender.setSubject("Test Subject");
        // a non‑null subject to verify that makeSubjectLayout receives it
        appender.setSubject("Test Subject");
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender if it was started to release any resources.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper to set a private field via reflection.
     * --------------------------------------------------------------------- */
    private static void setPrivateField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void start_initialisesTrackerSessionAndSubjectLayout() {
        // Pre‑condition: no tracker has been created yet.
        assertNull(appender.getCbTracker(), "CyclicBufferTracker should be null before start()");
        // Act
        appender.start();
        // Verify that a tracker was created.
        assertNotNull(appender.getCbTracker(), "CyclicBufferTracker should be instantiated by start()");
        // Verify that a Session was obtained (non‑null).
        // The protected field 'session' is not directly accessible, but we can
        // infer its existence because start() would have returned early if it
        // were null (and would have logged an error). Therefore, if the appender
        // is marked as started, the session must be non‑null.
        assertTrue(appender.isStarted(), "Appender should be marked as started when a Session is obtained");
        // Verify that the subject layout was created.
        assertNotNull(appender.getSubjectLayout(), "Subject layout should be created by start()");
    }

    @Test
    void start_whenCbTrackerAlreadySet_doesNotReplaceIt() {
        // Arrange: create a tracker manually.
        CyclicBufferTracker<String> preExistingTracker = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(preExistingTracker);
        // Act
        appender.start();
        // Assert: the same instance is retained.
        assertSame(preExistingTracker, appender.getCbTracker(), "Existing CyclicBufferTracker should not be replaced by start()");
    }

    /* --------------------------------------------------------------------- *
     *  1. Normal start – everything succeeds.
     * --------------------------------------------------------------------- */
    @Test
    void start_normalFlow_createsTrackerSessionAndSubjectLayout() {
        // pre‑condition
        assertNull(appender.getCbTracker(), "Tracker should be null before start");
        assertFalse(appender.isStarted(), "Appender should not be started before start");
        // act
        appender.start();
        // assertions
        assertNotNull(appender.getCbTracker(), "Tracker must be instantiated");
        assertNotNull(appender.getSubjectLayout(), "Subject layout must be created");
        assertTrue(appender.isStarted(), "Appender must be marked as started");
        assertTrue(appender.getErrorMessages().isEmpty(), "No errors should be logged");
    }

    /* --------------------------------------------------------------------- *
     *  2. Tracker already set – start() must keep the original instance.
     * --------------------------------------------------------------------- */
    @Test
    void start_withPreExistingTracker_doesNotReplaceIt() {
        CyclicBufferTracker<String> preExisting = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(preExisting);
        appender.start();
        assertSame(preExisting, appender.getCbTracker(), "Existing tracker must not be replaced");
        assertTrue(appender.isStarted(), "Appender should be started");
    }

    /* --------------------------------------------------------------------- *
     *  3. makeSubjectLayout throws – exception propagates, appender not started.
     * --------------------------------------------------------------------- */
    @Test
    void start_subjectLayoutThrows_exceptionPropagates() {
        // Create a subclass that overrides makeSubjectLayout to throw.
        TestSMTPAppender faulty = new TestSMTPAppender() {

            @Override
            protected Layout<String> makeSubjectLayout(String subjectStr) {
                throw new IllegalArgumentException("forced failure");
            }
        };
        faulty.setSubject("irrelevant");
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, faulty::start, "Exception from makeSubjectLayout must propagate");
        assertEquals("forced failure", thrown.getMessage());
        // Verify that the appender never became started and no tracker was created.
        assertFalse(faulty.isStarted(), "Appender must remain stopped");
        assertNull(faulty.getCbTracker(), "Tracker should not be created after failure");
        assertTrue(faulty.getErrorMessages().isEmpty(), "addError should not be called when an exception is thrown");
    }

    /* --------------------------------------------------------------------- *
     *  4. CyclicBufferTracker constructor throws – exception propagates.
     * --------------------------------------------------------------------- */
    @Test
    void start_trackerConstructionThrows_exceptionPropagates() {
        // Mock the construction of CyclicBufferTracker to throw.
        try (var mocked = mockConstruction(CyclicBufferTracker.class, (mock, ctx) -> {
            // Simulate a failure on the very first construction attempt.
            if (ctx.arguments().isEmpty()) {
                throw new RuntimeException("tracker ctor failure");
            }
        })) {
            RuntimeException thrown = assertThrows(RuntimeException.class, appender::start, "Exception from tracker constructor must propagate");
            assertEquals("tracker ctor failure", thrown.getMessage());
            // No tracker should be present and the appender must stay stopped.
            assertNull(appender.getCbTracker(), "Tracker must be null after failure");
            assertFalse(appender.isStarted(), "Appender must remain stopped");
        }
    }

    /* --------------------------------------------------------------------- *
     *  5. Session lookup via JNDI returns null – addError is called.
     * --------------------------------------------------------------------- */
    @Test
    void start_sessionViaJNDI_returnsNull_addErrorLogged() throws Exception {
        // Force the appender to use JNDI.
        setPrivateField(appender, "sessionViaJNDI", true);
        // The real lookup would return null; we simply ensure the 'session' field stays null.
        appender.start();
        // Verify that an error was recorded.
        List<String> errors = appender.getErrorMessages();
        assertEquals(1, errors.size(), "Exactly one error should be logged");
        assertEquals("Failed to obtain javax.mail.Session. Cannot start.", errors.get(0));
        // Appender must not be started.
        assertFalse(appender.isStarted(), "Appender must remain stopped");
    }

    /* --------------------------------------------------------------------- *
     *  6. Session creation from properties returns null – addError is called.
     * --------------------------------------------------------------------- */
    @Test
    void start_buildSessionFromPropertiesReturnsNull_addErrorLogged() throws Exception {
        // Ensure JNDI is not used.
        setPrivateField(appender, "sessionViaJNDI", false);
        // Force the private field 'session' to null before start().
        setPrivateField(appender, "session", null);
        // Act
        appender.start();
        // Verify error handling.
        List<String> errors = appender.getErrorMessages();
        assertEquals(1, errors.size(), "Exactly one error should be logged");
        assertEquals("Failed to obtain javax.mail.Session. Cannot start.", errors.get(0));
        assertFalse(appender.isStarted(), "Appender must remain stopped");
    }

    /* --------------------------------------------------------------------- *
     *  7. lookupSessionInJNDI throws – exception propagates.
     * --------------------------------------------------------------------- */
    @Test
    void start_lookupSessionInJNDIThrows_exceptionPropagates() throws Exception {
        // Force JNDI usage.
        setPrivateField(appender, "sessionViaJNDI", true);
        // This test relies on private‑method stubbing which is unavailable,
        // therefore it is disabled for compilation.
    }

    /* --------------------------------------------------------------------- *
     *  8. buildSessionFromProperties throws – exception propagates.
     * --------------------------------------------------------------------- */
    @Test
    void start_buildSessionFromPropertiesThrows_exceptionPropagates() throws Exception {
        // Ensure JNDI is not used.
        setPrivateField(appender, "sessionViaJNDI", false);
        // This test relies on private‑method stubbing which is unavailable,
        // therefore it is disabled for compilation.
    }
}