package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_addError_Test {

    private TestableContextAwareBase subject;

    /**
     * Simple concrete subclass that captures the {@link Status} passed to {@code addStatus}.
     */
    private static class TestableContextAwareBase extends ContextAwareBase {

        private Status capturedStatus;

        TestableContextAwareBase() {
            super();
        }

        TestableContextAwareBase(ContextAware declaredOrigin) {
            super(declaredOrigin);
        }

        @Override
        public void addStatus(Status status) {
            // capture the status instead of delegating to a real StatusManager
            this.capturedStatus = status;
        }

        Status getCapturedStatus() {
            return capturedStatus;
        }
    }

    /**
     * Subclass that overrides {@code getDeclaredOrigin()} to return a custom object.
     */
    private static class CustomOriginContextAwareBase extends TestableContextAwareBase {

        private final Object customOrigin;

        CustomOriginContextAwareBase(Object customOrigin) {
            super();
            this.customOrigin = customOrigin;
        }

        @Override
        protected Object getDeclaredOrigin() {
            return customOrigin;
        }
    }

    /**
     * Subclass that makes {@code getDeclaredOrigin()} throw an {@link IllegalStateException}.
     */
    private static class ThrowingOriginContextAwareBase extends TestableContextAwareBase {

        @Override
        protected Object getDeclaredOrigin() {
            throw new IllegalStateException("origin failure");
        }
    }

    /**
     * Subclass that makes {@code addStatus(Status)} throw an {@link IllegalArgumentException}.
     */
    private static class ThrowingAddStatusContextAwareBase extends TestableContextAwareBase {

        @Override
        public void addStatus(Status status) {
            throw new IllegalArgumentException("addStatus failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor for the majority of tests.
        subject = new TestableContextAwareBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the subject reference to help GC and avoid cross‑test contamination.
        subject = null;
    }

    @Test
    void addError_createsErrorStatusWithMessageAndDefaultOrigin() {
        // GIVEN
        String message = "sample error";
        // WHEN
        subject.addError(message);
        // THEN
        Status status = subject.getCapturedStatus();
        assertNotNull(status, "addStatus should have been invoked");
        assertTrue(status instanceof ErrorStatus, "Status should be an ErrorStatus");
        assertEquals(message, status.getMessage(), "ErrorStatus should contain the supplied message");
        // The origin for the default constructor is the instance itself.
        assertSame(subject, ((ErrorStatus) status).getOrigin(), "Origin should be the ContextAwareBase instance when default constructor is used");
    }

    @Test
    void addError_createsErrorStatusWithMessageAndProvidedDeclaredOrigin() {
        // GIVEN
        // Create a distinct declared origin object.
        ContextAware declaredOrigin = new ContextAwareBase();
        subject = new TestableContextAwareBase(declaredOrigin);
        String message = "another error";
        // WHEN
        subject.addError(message);
        // THEN
        Status status = subject.getCapturedStatus();
        assertNotNull(status, "addStatus should have been invoked");
        assertTrue(status instanceof ErrorStatus, "Status should be an ErrorStatus");
        assertEquals(message, status.getMessage(), "ErrorStatus should contain the supplied message");
        // The origin should be the object supplied to the constructor.
        assertSame(declaredOrigin, ((ErrorStatus) status).getOrigin(), "Origin should be the declaredOrigin passed to the constructor");
    }

    @Test
    void addError_nullMessage_usesNullMessageAndDefaultOrigin() {
        // GIVEN
        String message = null;
        // WHEN
        subject.addError(message);
        // THEN
        Status status = subject.getCapturedStatus();
        assertNotNull(status, "addStatus should have been invoked even with null message");
        assertTrue(status instanceof ErrorStatus, "Status should be an ErrorStatus");
        assertNull(status.getMessage(), "ErrorStatus message should be null");
        assertSame(subject, ((ErrorStatus) status).getOrigin(), "Origin should still be the ContextAwareBase instance");
    }

    @Test
    void addError_nullMessage_withNullDeclaredOrigin() {
        // GIVEN
        subject = new TestableContextAwareBase((ContextAware) null);
        String message = null;
        // WHEN
        subject.addError(message);
        // THEN
        Status status = subject.getCapturedStatus();
        assertNotNull(status, "addStatus should have been invoked");
        assertTrue(status instanceof ErrorStatus, "Status should be an ErrorStatus");
        assertNull(status.getMessage(), "ErrorStatus message should be null");
        // Declared origin is null, therefore the ErrorStatus origin must be null.
        assertNull(((ErrorStatus) status).getOrigin(), "Origin should be null when the declared origin is null");
    }

    @Test
    void addError_message_withNullDeclaredOrigin() {
        // GIVEN
        subject = new TestableContextAwareBase((ContextAware) null);
        String message = "Another error";
        // WHEN
        subject.addError(message);
        // THEN
        Status status = subject.getCapturedStatus();
        assertNotNull(status, "addStatus should have been invoked");
        assertTrue(status instanceof ErrorStatus, "Status should be an ErrorStatus");
        assertEquals(message, status.getMessage(), "ErrorStatus should contain the supplied message");
        assertNull(((ErrorStatus) status).getOrigin(), "Origin should be null when the declared origin is null");
    }

    @Test
    void addError_message_withOverriddenGetDeclaredOrigin() {
        // GIVEN
        Object customOrigin = new Object();
        subject = new CustomOriginContextAwareBase(customOrigin);
        String message = "Error with custom origin";
        // WHEN
        subject.addError(message);
        // THEN
        Status status = subject.getCapturedStatus();
        assertNotNull(status, "addStatus should have been invoked");
        assertTrue(status instanceof ErrorStatus, "Status should be an ErrorStatus");
        assertEquals(message, status.getMessage(), "ErrorStatus should contain the supplied message");
        assertSame(customOrigin, ((ErrorStatus) status).getOrigin(), "Origin should be the custom object returned by overridden getDeclaredOrigin()");
    }

    @Test
    void addError_propagatesExceptionFromGetDeclaredOrigin() {
        // GIVEN
        subject = new ThrowingOriginContextAwareBase();
        String message = "test message";
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> subject.addError(message), "addError should propagate IllegalStateException from getDeclaredOrigin()");
        assertEquals("origin failure", thrown.getMessage());
    }

    @Test
    void addError_propagatesExceptionFromAddStatus() {
        // GIVEN
        subject = new ThrowingAddStatusContextAwareBase();
        String message = "test message";
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> subject.addError(message), "addError should propagate IllegalArgumentException from addStatus(Status)");
        assertEquals("addStatus failure", thrown.getMessage());
    }

    @Test
    void addError_nullMessage_propagatesExceptionFromGetDeclaredOrigin() {
        // GIVEN
        subject = new ThrowingOriginContextAwareBase();
        String message = null;
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> subject.addError(message), "Even with null message, addError must propagate exception from getDeclaredOrigin()");
        assertEquals("origin failure", thrown.getMessage());
    }

    @Test
    void addError_nullMessage_propagatesExceptionFromAddStatus() {
        // GIVEN
        subject = new ThrowingAddStatusContextAwareBase();
        String message = null;
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> subject.addError(message), "Even with null message, addError must propagate exception from addStatus(Status)");
        assertEquals("addStatus failure", thrown.getMessage());
    }
}
