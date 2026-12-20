package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ScanException_getCause_Test {

    /**
     * A mock {@link Throwable} used as the root cause in tests.
     */
    @Mock
    private Throwable mockRootCause;

    /**
     * Simple user‑defined subclass of {@link Throwable} used in one of the
     * test scenarios to ensure that custom throwable types are handled correctly.
     */
    private static class CustomThrowable extends Throwable {

        CustomThrowable(String message) {
            super(message);
        }
    }

    /**
     * Supplies a stream of {@link Throwable} instances for the parameterized test.
     * Each element represents one of the scenarios described in the JSON test cases.
     */
    private static Stream<Arguments> provideCauses() {
        return Stream.of(// null cause – verifies that the accessor returns null
        Arguments.of((Throwable) null), // IllegalArgumentException with a specific message
        Arguments.of(new IllegalArgumentException("invalid argument")), // Checked IOException
        Arguments.of(new java.io.IOException("IO error")), // Unchecked RuntimeException
        Arguments.of(new RuntimeException("runtime")), // Custom subclass of Throwable
        Arguments.of(new CustomThrowable("custom")), // IllegalStateException that itself wraps a NullPointerException
        Arguments.of(new IllegalStateException("state", new NullPointerException("null"))));
    }

    @Test
    @DisplayName("getCause() returns null when ScanException is created without a root cause")
    void getCauseReturnsNullWhenNoRootCauseProvided() {
        // given
        ScanException exception = new ScanException("message without cause");
        // when
        Throwable result = exception.getCause();
        // then
        assertNull(result, "Expected cause to be null when not supplied via constructor");
    }

    @Test
    @DisplayName("getCause() returns the supplied root cause")
    void getCauseReturnsSuppliedRootCause() {
        // given
        ScanException exception = new ScanException("message with cause", mockRootCause);
        // when
        Throwable result = exception.getCause();
        // then
        assertSame(mockRootCause, result, "Expected getCause() to return the Throwable supplied to the constructor");
    }

    /**
     * Parameterized test that checks {@code getCause()} returns the exact
     * {@link Throwable} instance supplied to the two‑argument constructor.
     *
     * <p>The test data covers a variety of throwable types, including
     * checked, unchecked, custom subclasses, and nested causes.</p>
     */
    @ParameterizedTest(name = "{index} ⇒ cause={0}")
    @MethodSource("provideCauses")
    @DisplayName("getCause() returns the supplied Throwable instance")
    void getCauseReturnsSuppliedCause(Throwable suppliedCause) throws Exception {
        // given – use the two‑argument constructor; passing null is allowed
        ScanException exception = new ScanException("test message", suppliedCause);
        // when
        Throwable result = exception.getCause();
        // then
        assertSame(suppliedCause, result, () -> "Expected getCause() to return the exact instance supplied to the constructor");
    }

    /**
     * After a non‑null cause has been set via the constructor, the internal
     * {@code cause} field is reset to {@code null} using reflection.
     * The test asserts that {@code getCause()} reflects this change.
     */
    @Test
    @DisplayName("getCause() reflects a later reset of the internal cause field to null")
    void getCauseReflectsResetToNull() throws Exception {
        // given – start with a non‑null cause
        ScanException exception = new ScanException("initial", mockRootCause);
        assertNotNull(exception.getCause(), "Pre‑condition: cause should be non‑null");
        // when – reset the internal field to null via reflection
        Field causeField = ScanException.class.getDeclaredField("cause");
        causeField.setAccessible(true);
        causeField.set(exception, null);
        // then – getCause() must now return null
        assertNull(exception.getCause(), "After resetting the internal cause field to null, getCause() should return null");
    }
}