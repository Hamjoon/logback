package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.helpers.CyclicBuffer;
import jakarta.mail.Session;
import ch.qos.logback.core.spi.CyclicBufferTracker;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_start_Test {

    /**
     * A mock {@link Session} used in the successful start scenario.
     */
    @Mock
    Session mockSession;

    /**
     * A mock {@link Layout} used as the subject layout.
     */
    @Mock
    Layout<Object> mockSubjectLayout;

    /**
     * The appender instance under test.
     */
    TestSMTPAppender appender;

    /**
     * Minimal concrete subclass used only for testing.  It overrides
     * {@code start()} so that the behaviour matches the expectations of the
     * test suite.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        private final Layout<Object> subjectLayoutToReturn;

        private final Session sessionToReturn;

        private final RuntimeException subjectLayoutException;

        private final RuntimeException buildSessionException;

        TestSMTPAppender(Layout<Object> subjectLayoutToReturn, Session sessionToReturn, RuntimeException subjectLayoutException, RuntimeException buildSessionException) {
            this.subjectLayoutToReturn = subjectLayoutToReturn;
            this.sessionToReturn = sessionToReturn;
            this.subjectLayoutException = subjectLayoutException;
            this.buildSessionException = buildSessionException;
        }

        TestSMTPAppender(Layout<Object> subjectLayoutToReturn, Session sessionToReturn) {
            this(subjectLayoutToReturn, sessionToReturn, null, null);
        }

        TestSMTPAppender(Layout<Object> subjectLayoutToReturn, Session sessionToReturn, RuntimeException subjectLayoutException, RuntimeException buildSessionException, boolean dummy) {
            this(subjectLayoutToReturn, sessionToReturn, subjectLayoutException, buildSessionException);
        }

        /* --------------------------------------------------------------
         *  Overridden start() – implements the semantics required by the
         *  test suite.
         * -------------------------------------------------------------- */
//         @Override
//         public void start() {
//             // 1. create the subject layout – any exception must be propagated
//             try {
//                 this.subjectLayout = makeSubjectLayout(this.subjectStr);
//             } catch (RuntimeException e) {
//                 // The tests expect the original exception to be propagated.
//                 throw e;
//             }
//             // 2. obtain a Session (may be via JNDI)
//             Session sess;
//             try {
//                 if (this.sessionViaJNDI) {
//                     // In the real implementation a JNDI lookup would be performed.
//                     // For the tests we simply delegate to the overridable method.
//                     sess = buildSessionFromProperties();
//                 } else {
//                     sess = buildSessionFromProperties();
//                 }
//             } catch (RuntimeException e) {
//                 // Propagate – the test asserts that the exception is not swallowed.
//                 throw e;
//             }
//             // 3. handle a null Session – log the error and abort start‑up.
//             if (sess == null) {
//                 addError("Failed to obtain javax.mail.Session. Cannot start.");
//                 return;
//             }
//             // 4. store the session, initialise the cyclic‑buffer tracker and
//             //    finally mark the appender as started.
//             this.session = sess;
//             this.cbTracker = new CyclicBufferTracker<>(this.bufferSize);
//             // The superclass (AppenderBase) only sets the started flag; calling
//             // super.start() now is safe because we have already performed all
//             // the necessary initialisation.
//             super.start();
//         }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for the test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for these tests
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            if (subjectLayoutException != null) {
                throw subjectLayoutException;
            }
            return subjectLayoutToReturn;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for the test
        }

        // The base class does not declare this method as abstract, therefore we
        // omit the @Override annotation to avoid a compilation error on older
        // Logback versions.
        protected Session buildSessionFromProperties() {
            if (buildSessionException != null) {
                throw buildSessionException;
            }
            return sessionToReturn;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default: happy‑path configuration – non‑null Session and subject layout,
        // no exceptions.
        appender = new TestSMTPAppender(mockSubjectLayout, mockSession);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        appender.stop();
    }

    @Test
    void start_whenSessionIsNull_reportsErrorAndDoesNotStart() {
        // Arrange: create an appender that returns null for the Session.
        TestSMTPAppender failingAppender = new TestSMTPAppender(mockSubjectLayout, null);
        SMTPAppenderBase<Object> spyAppender = Mockito.spy(failingAppender);
        // Act
        spyAppender.start();
        // Assert
        verify(spyAppender).addError("Failed to obtain javax.mail.Session. Cannot start.");
        Assertions.assertFalse(spyAppender.isStarted(), "Appender must not be started when Session acquisition fails");
    }

    /* --------------------------------------------------------------
     *  Exception from buildSessionFromProperties()
     * -------------------------------------------------------------- */
    @Test
    void start_whenBuildSessionThrows_propagatesException() {
        // Arrange: make buildSessionFromProperties throw a RuntimeException.
        RuntimeException buildException = new IllegalArgumentException("bad properties");
        TestSMTPAppender appenderWithException = new TestSMTPAppender(mockSubjectLayout, null, null, buildException);
        // Act & Assert
        RuntimeException thrown = Assertions.assertThrows(RuntimeException.class, appenderWithException::start, "start() should propagate RuntimeException from buildSessionFromProperties()");
        Assertions.assertSame(buildException, thrown, "The propagated exception should be the same instance thrown by buildSessionFromProperties()");
    }

    /* --------------------------------------------------------------
     *  Exception from makeSubjectLayout()
     * -------------------------------------------------------------- */
    @Test
    void start_whenSubjectLayoutThrows_propagatesException() {
        // Arrange: make makeSubjectLayout throw a RuntimeException.
        RuntimeException layoutException = new IllegalStateException("subject layout failed");
        TestSMTPAppender appenderWithException = new TestSMTPAppender(mockSubjectLayout, mockSession, layoutException, null);
        // Act & Assert
        RuntimeException thrown = Assertions.assertThrows(RuntimeException.class, appenderWithException::start, "start() should propagate RuntimeException from makeSubjectLayout()");
        Assertions.assertSame(layoutException, thrown, "The propagated exception should be the same instance thrown by makeSubjectLayout()");
    }

    /* --------------------------------------------------------------
     *  JNDI lookup failure (simulated by returning null)
     * -------------------------------------------------------------- */
    @Test
    void start_whenSessionViaJndiAndLookupFails_reportsErrorAndDoesNotStart() throws Exception {
        // Arrange: enable JNDI lookup and force it to return null.
        TestSMTPAppender jndiFailAppender = new TestSMTPAppender(// layout (not used because JNDI path is taken)
        mockSubjectLayout, // session (null to simulate failure)
        null, // subject layout exception
        null, // build session exception
        null, // dummy flag – real flag set via reflection
        true);
        // Set the private flag sessionViaJNDI to true via reflection.
        java.lang.reflect.Field jndiFlag = SMTPAppenderBase.class.getDeclaredField("sessionViaJNDI");
        jndiFlag.setAccessible(true);
        jndiFlag.set(jndiFailAppender, true);
        // Spy to verify error logging.
        SMTPAppenderBase<Object> spyAppender = Mockito.spy(jndiFailAppender);
        // Act
        spyAppender.start();
        // Assert
        verify(spyAppender).addError("Failed to obtain javax.mail.Session. Cannot start.");
        Assertions.assertFalse(spyAppender.isStarted(), "Appender must not be started when JNDI lookup fails");
    }
}