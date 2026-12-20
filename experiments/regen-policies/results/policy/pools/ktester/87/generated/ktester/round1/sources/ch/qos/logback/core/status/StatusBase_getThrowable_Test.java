package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class StatusBase_getThrowable_Test {

    private TestStatus statusWithThrowable;

    private TestStatus statusWithoutThrowable;

    /**
     * Simple concrete implementation of {@link StatusBase} used only for testing.
     */
    private static class TestStatus extends StatusBase {

        TestStatus(int level, String msg, Object origin) {
            super(level, msg, origin);
        }

        TestStatus(int level, String msg, Object origin, Throwable t) {
            super(level, msg, origin, t);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a status that carries a throwable.
        Throwable cause = new IllegalArgumentException("test cause");
        statusWithThrowable = new TestStatus(Status.ERROR, "error with cause", this, cause);
        // Create a status that does NOT carry a throwable.
        statusWithoutThrowable = new TestStatus(Status.INFO, "info without cause", this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly necessary but keeps the test tidy.
        statusWithThrowable = null;
        statusWithoutThrowable = null;
    }

    @Test
    void getThrowable_returnsProvidedThrowable() {
        // given – statusWithThrowable was created in @BeforeEach with a known throwable
        Throwable expected = new IllegalArgumentException("test cause");
        // when
        Throwable actual = statusWithThrowable.getThrowable();
        // then
        assertNotNull(actual, "Throwable should not be null when supplied via constructor");
        assertEquals(expected.getClass(), actual.getClass(), "Returned throwable should be of the same type as the supplied one");
        assertEquals(expected.getMessage(), actual.getMessage(), "Returned throwable should preserve the original message");
    }

    @Test
    void getThrowable_returnsNullWhenNoThrowableSupplied() {
        // given – statusWithoutThrowable was created without a throwable
        // when
        Throwable actual = statusWithoutThrowable.getThrowable();
        // then
        assertNull(actual, "Throwable should be null when none is supplied to the constructor");
    }

    @Test
    void getThrowable_returnsIOExceptionWhenSetViaConstructor() {
        // given – a status created with an IOException
        IOException ioException = new IOException("IO failure");
        TestStatus status = new TestStatus(Status.WARN, "warn with IO", this, ioException);
        // when
        Throwable actual = status.getThrowable();
        // then
        assertNotNull(actual, "Throwable should not be null");
        assertSame(ioException, actual, "Getter must return the exact IOException instance supplied");
    }

    @Test
    void getThrowable_returnsRuntimeExceptionAfterConstruction() {
        // given – a status initially without a throwable
        TestStatus status = new TestStatus(Status.INFO, "debug", this);
        IllegalArgumentException iae = new IllegalArgumentException("bad argument");
        // when – mutate the protected field directly (same package)
        status.throwable = iae;
        Throwable actual = status.getThrowable();
        // then
        assertNotNull(actual, "Throwable should not be null after manual assignment");
        assertSame(iae, actual, "Getter must reflect the RuntimeException assigned after construction");
    }

    @Test
    void getThrowable_reflectsChangeAfterConstruction() {
        // given – status with an initial Error
        Error initialError = new Error("initial error");
        TestStatus status = new TestStatus(Status.ERROR, "error", this, initialError);
        NullPointerException npe = new NullPointerException("later NPE");
        // when – reassign the field
        status.throwable = npe;
        Throwable actual = status.getThrowable();
        // then
        assertSame(npe, actual, "Getter should return the most recently assigned throwable");
    }

    @Test
    void getThrowable_returnsNullAfterExplicitReset() {
        // given – status with a throwable
        TestStatus status = new TestStatus(Status.INFO, "info", this, new RuntimeException("temp"));
        // when – reset to null
        status.throwable = null;
        Throwable actual = status.getThrowable();
        // then
        assertNull(actual, "Getter must return null after the field is explicitly reset");
    }

    @Test
    void getThrowable_returnsSameInstanceOnMultipleCalls() {
        // given – a status with a specific throwable
        IllegalStateException ise = new IllegalStateException("state problem");
        TestStatus status = new TestStatus(Status.ERROR, "error", this, ise);
        // when – invoke getter multiple times
        Throwable firstCall = status.getThrowable();
        Throwable secondCall = status.getThrowable();
        // then
        assertSame(firstCall, secondCall, "Multiple calls should return the identical throwable instance");
    }
}
