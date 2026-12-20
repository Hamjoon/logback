package ch.qos.logback.core.spi;

import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_addError_2_Test {

    /**
     * Captured status passed to {@link ContextAwareBase#addStatus(Status)}.
     */
    private Status capturedStatus;

    private TestableContextAwareBase subject;

    /**
     * Simple concrete subclass that records the status passed to {@code addStatus}.
     */
    private static class TestableContextAwareBase extends ContextAwareBase {

        private final ContextAwareBase_addError_2_Test testInstance;

        TestableContextAwareBase(ContextAwareBase_addError_2_Test testInstance) {
            this.testInstance = testInstance;
        }

        @Override
        public void addStatus(Status status) {
            // Store the status so the test can assert on it.
            testInstance.capturedStatus = status;
        }
    }

    /**
     * Subclass that overrides {@link ContextAwareBase#getDeclaredOrigin()}.
     * Allows us to inject a custom origin object (including {@code null}).
     */
    private static class TestableContextAwareBaseWithOrigin extends ContextAwareBase {

        private final ContextAwareBase_addError_2_Test testInstance;

        private final Object customOrigin;

        TestableContextAwareBaseWithOrigin(ContextAwareBase_addError_2_Test testInstance, Object customOrigin) {
            this.testInstance = testInstance;
            this.customOrigin = customOrigin;
        }

        @Override
        public void addStatus(Status status) {
            testInstance.capturedStatus = status;
        }

        @Override
        protected Object getDeclaredOrigin() {
            return customOrigin;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        subject = new TestableContextAwareBase(this);
        capturedStatus = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references to help GC (not strictly required).
        subject = null;
        capturedStatus = null;
    }

    /**
     * Supplies all combinations from the *basic behavior* JSON group.
     * Each argument consists of:
     * <ul>
     *   <li>the message (may be {@code null})</li>
     *   <li>the throwable (may be {@code null})</li>
     * </ul>
     */
    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(// Standard case – non‑null message & throwable
        Arguments.of("Test error message", new IllegalArgumentException("illegal")), // Null message, non‑null throwable
        Arguments.of(null, new RuntimeException("runtime")), // Non‑null message, null throwable
        Arguments.of("Another error", null), // Both null
        Arguments.of(null, null), // Origin test – we will verify origin later in a separate test
        Arguments.of("Origin test", new Exception()));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// Empty string message, null throwable
        Arguments.of("", null), // Whitespace‑only message, non‑null throwable
        Arguments.of("   ", new IllegalStateException("state")), // Unicode characters in message
        Arguments.of("Unicode – 測試", new RuntimeException("runtime")), // Very long message (5000+ chars)
        Arguments.of("Long message " + "x".repeat(5000), new Exception("ex")), // Throwable with a cause chain
        Arguments.of("Cause chain test", new Exception("top", new IllegalArgumentException("root cause"))), // Throwable with suppressed exception
        Arguments.of("Suppressed exception test", createExceptionWithSuppressed()), // Throwable that is a subclass of Error
        Arguments.of("Error subclass test", new AssertionError("assertion failed")));
    }

    /**
     * Helper that creates an {@link Exception} with a suppressed exception.
     */
    private static Exception createExceptionWithSuppressed() {
        Exception main = new Exception("main");
        main.addSuppressed(new IllegalStateException("suppressed"));
        return main;
    }

    @Test
    void addError_shouldCreateErrorStatusWithCorrectMessageThrowableAndOrigin() {
        // GIVEN
        String expectedMessage = "Something went wrong";
        RuntimeException expectedThrowable = new RuntimeException("root cause");
        // WHEN
        subject.addError(expectedMessage, expectedThrowable);
        // THEN
        assertNotNull(capturedStatus, "addStatus should have been called with a Status");
        assertTrue(capturedStatus instanceof ErrorStatus, "The created status should be an instance of ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) capturedStatus;
        assertEquals(expectedMessage, errorStatus.getMessage(), "ErrorStatus should contain the supplied message");
        assertEquals(expectedThrowable, errorStatus.getThrowable(), "ErrorStatus should contain the supplied throwable");
        assertSame(subject, errorStatus.getOrigin(), "ErrorStatus origin should be the ContextAwareBase instance (declaredOrigin)");
    }

    @ParameterizedTest(name = "[{index}] msg={0}, throwable={1}")
    @MethodSource("basicBehaviorProvider")
    void addError_basicBehavior_createsCorrectErrorStatus(String msg, Throwable ex) {
        // WHEN
        subject.addError(msg, ex);
        // THEN
        assertNotNull(capturedStatus, "addStatus should have been called");
        assertTrue(capturedStatus instanceof ErrorStatus, "The created status must be an instance of ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) capturedStatus;
        assertEquals(msg, errorStatus.getMessage(), "ErrorStatus should contain the supplied message (including null)");
        assertEquals(ex, errorStatus.getThrowable(), "ErrorStatus should contain the supplied throwable (including null)");
        // By default ContextAwareBase#getDeclaredOrigin() returns the instance itself,
        // therefore the origin should be the subject.
        assertSame(subject, errorStatus.getOrigin(), "ErrorStatus origin should be the ContextAwareBase instance (declaredOrigin)");
    }

    @Test
    void addError_originIsCustomObject_originStoredInErrorStatus() {
        // GIVEN a custom origin object
        Object customOrigin = new Object();
        TestableContextAwareBaseWithOrigin customSubject = new TestableContextAwareBaseWithOrigin(this, customOrigin);
        // ensure clean state
        capturedStatus = null;
        // WHEN
        customSubject.addError("Origin test", new Exception());
        // THEN
        assertNotNull(capturedStatus, "addStatus should have been called");
        assertTrue(capturedStatus instanceof ErrorStatus, "Status must be an ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) capturedStatus;
        assertSame(customOrigin, errorStatus.getOrigin(), "ErrorStatus origin must be the custom object returned by getDeclaredOrigin()");
    }

    @Test
    void addError_originIsNull_originStoredAsNullInErrorStatus() {
        // GIVEN a subclass that returns null as origin
        TestableContextAwareBaseWithOrigin nullOriginSubject = new TestableContextAwareBaseWithOrigin(this, null);
        capturedStatus = null;
        // WHEN
        nullOriginSubject.addError("Null origin", new IllegalStateException());
        // THEN
        assertNotNull(capturedStatus, "addStatus should have been called");
        assertTrue(capturedStatus instanceof ErrorStatus, "Status must be an ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) capturedStatus;
        assertNull(errorStatus.getOrigin(), "ErrorStatus origin should be null when getDeclaredOrigin() returns null");
    }

    @ParameterizedTest(name = "[{index}] msg={0}, throwable={1}")
    @MethodSource("edgeCasesProvider")
    void addError_edgeCases_behaviourIsConsistent(String msg, Throwable ex) {
        // WHEN
        subject.addError(msg, ex);
        // THEN
        assertNotNull(capturedStatus, "addStatus should have been called");
        assertTrue(capturedStatus instanceof ErrorStatus, "The created status must be an ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) capturedStatus;
        assertEquals(msg, errorStatus.getMessage(), "ErrorStatus should retain the exact message (including empty/whitespace/Unicode/long)");
        assertEquals(ex, errorStatus.getThrowable(), "ErrorStatus should retain the exact throwable (including cause chain, suppressed, or Error subclass)");
        // Origin should still be the default instance.
        assertSame(subject, errorStatus.getOrigin(), "ErrorStatus origin should be the ContextAwareBase instance");
    }
}