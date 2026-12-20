package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Iterator;

@ExtendWith(MockitoExtension.class)
class StatusBase_getThrowable_Test {

    private static final int LEVEL = Status.INFO;

    private static final String MESSAGE = "test message";

    private static final Object ORIGIN = new Object();

    private RuntimeException testException;

    private RuntimeException runtimeException;

    private IllegalArgumentException illegalArgumentException;

    private AssertionError assertionError;

    private Exception checkedException;

    private IllegalStateException illegalStateExceptionWithCause;

    @BeforeEach
    void setupBeforeEach() {
        runtimeException = new RuntimeException("original");
        illegalArgumentException = new IllegalArgumentException("test exception");
        assertionError = new AssertionError("assertion failed");
        checkedException = new Exception("checked exception");
        illegalStateExceptionWithCause = new IllegalStateException("cause chain", new IllegalArgumentException("inner"));
    }

    @AfterEach
    void teardownAfterEach() {
        runtimeException = null;
        illegalArgumentException = null;
        assertionError = null;
        checkedException = null;
        illegalStateExceptionWithCause = null;
    }

    /**
     * Helper method to create a concrete {@link StatusBase} instance.
     */
    private StatusBase createStatusBase(int level, String message, Object origin, Throwable t) {
        return new StatusBase(level, message, origin, t) {
        };
    }

    /**
     * Helper method to create a concrete {@link StatusBase} without a throwable.
     */
    private StatusBase createStatusBase(int level, String message, Object origin) {
        return new StatusBase(level, message, origin) {
        };
    }

    /**
     * Verify that {@code getThrowable()} returns the exact {@link Throwable}
     * instance supplied to the constructor.
     */
    @Test
    void getThrowable_returnsProvidedThrowable() {
        // Given: a concrete StatusBase with a non‑null throwable
        StatusBase status = new StatusBase(LEVEL, MESSAGE, ORIGIN, testException) {
        };
        // When
        Throwable result = status.getThrowable();
        // Then
        assertSame(testException, result, "getThrowable() should return the same Throwable instance that was passed to the constructor");
    }

    /**
     * Verify that {@code getThrowable()} returns {@code null} when the status
     * was created without a throwable.
     */
    @Test
    void getThrowable_returnsNullWhenNoThrowableProvided() {
        // Given: a concrete StatusBase with a null throwable
        StatusBase status = new StatusBase(LEVEL, MESSAGE, ORIGIN) {
        };
        // When
        Throwable result = status.getThrowable();
        // Then
        assertNull(result, "getThrowable() should return null when the status was constructed without a Throwable");
    }

    @Test
    void getThrowable_returnsProvidedIllegalArgumentException() {
        // Given
        StatusBase status = createStatusBase(LEVEL, MESSAGE, ORIGIN, illegalArgumentException);
        // When
        Throwable result = status.getThrowable();
        // Then
        assertSame(illegalArgumentException, result, "getThrowable() should return the exact IllegalArgumentException instance supplied");
    }

    @Test
    void getThrowable_reflectivelyUpdatedThrowableIsReturned() throws Exception {
        // Given a status with an initial RuntimeException
        StatusBase status = createStatusBase(LEVEL, MESSAGE, ORIGIN, runtimeException);
        // When: replace the internal throwable via reflection
        Field throwableField = StatusBase.class.getDeclaredField("throwable");
        throwableField.setAccessible(true);
        RuntimeException updated = new RuntimeException("updated");
        throwableField.set(status, updated);
        // Then: getThrowable reflects the new instance
        assertSame(updated, status.getThrowable(), "After reflective update, getThrowable() must return the new RuntimeException");
    }

    @Test
    void getThrowable_returnsProvidedAssertionError() {
        // Given
        StatusBase status = createStatusBase(LEVEL, MESSAGE, ORIGIN, assertionError);
        // When
        Throwable result = status.getThrowable();
        // Then
        assertSame(assertionError, result, "getThrowable() should return the exact AssertionError instance supplied");
    }

    @Test
    void getThrowable_returnsProvidedCheckedException() {
        // Given
        StatusBase status = createStatusBase(LEVEL, MESSAGE, ORIGIN, checkedException);
        // When
        Throwable result = status.getThrowable();
        // Then
        assertSame(checkedException, result, "getThrowable() should return the exact checked Exception instance supplied");
    }

    @Test
    void getThrowable_returnedReferenceIsSameInstance() {
        // Given
        StatusBase status = createStatusBase(LEVEL, MESSAGE, ORIGIN, runtimeException);
        // When
        Throwable retrieved = status.getThrowable();
        // Then
        assertSame(runtimeException, retrieved, "The returned Throwable should be the same instance stored internally");
    }

    @Test
    void getThrowable_setToNullViaReflectionReturnsNull() throws Exception {
        // Given a status with a non‑null throwable
        StatusBase status = createStatusBase(LEVEL, MESSAGE, ORIGIN, runtimeException);
        // When: set the field to null using reflection
        Field throwableField = StatusBase.class.getDeclaredField("throwable");
        throwableField.setAccessible(true);
        throwableField.set(status, null);
        // Then
        assertNull(status.getThrowable(), "After reflective null‑assignment, getThrowable() must return null");
    }

    @Test
    void getThrowable_preservesCauseChain() {
        // Given
        StatusBase status = createStatusBase(LEVEL, MESSAGE, ORIGIN, illegalStateExceptionWithCause);
        // When
        Throwable result = status.getThrowable();
        // Then
        assertSame(illegalStateExceptionWithCause, result, "Top‑level IllegalStateException should be returned");
        assertNotNull(result.getCause(), "Cause of the returned exception should not be null");
        assertEquals(IllegalArgumentException.class, result.getCause().getClass(), "Cause should be the original IllegalArgumentException");
        assertEquals("inner", result.getCause().getMessage(), "Cause message should be preserved");
    }

    @Test
    void getThrowable_unchangedAfterChildrenOperations() {
        // Given a status with a RuntimeException throwable
        StatusBase status = createStatusBase(LEVEL, MESSAGE, ORIGIN, runtimeException);
        // Create a simple child status (no throwable)
        StatusBase child = createStatusBase(LEVEL, "child", ORIGIN);
        // When: add and then remove the child
        status.add(child);
        assertTrue(status.hasChildren(), "Status should report having children after add");
        boolean removed = status.remove(child);
        assertTrue(removed, "Child removal should succeed");
        assertFalse(status.hasChildren(), "Status should report no children after removal");
        // Then: throwable must remain the original instance
        assertSame(runtimeException, status.getThrowable(), "Throwable must remain unchanged after child add/remove operations");
    }

    @Test
    void iteratorDoesNotAffectThrowable() {
        // Given a status with a throwable
        StatusBase status = createStatusBase(LEVEL, MESSAGE, ORIGIN, runtimeException);
        // When: iterating over children (none present)
        Iterator<Status> it = status.iterator();
        assertFalse(it.hasNext(), "Iterator should be empty for a status without children");
        // Then: throwable still unchanged
        assertSame(runtimeException, status.getThrowable(), "Throwable should stay the same after iterator usage");
    }
}
