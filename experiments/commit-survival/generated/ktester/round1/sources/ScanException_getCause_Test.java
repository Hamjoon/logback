package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ScanException_getCause_Test {

    @Mock
    private Throwable // used in the test that supplies a root cause
    mockCause;

    static Stream<Arguments> directFieldAssignmentProvider() {
        return Stream.of(Arguments.of(new Exception("innerException"), "Assign a non‑null Exception as cause"), Arguments.of(null, "Assign null as cause"));
    }

    @Test
    void getCause_returnsNullWhenNoRootCauseProvided() {
        // given
        ScanException exception = new ScanException("message without cause");
        // when
        Throwable result = exception.getCause();
        // then
        assertNull(result, "Cause should be null when not supplied via constructor");
    }

    @Test
    void getCause_returnsSuppliedRootCause() {
        // given
        ScanException exception = new ScanException("message with cause", mockCause);
        // when
        Throwable result = exception.getCause();
        // then
        assertSame(mockCause, result, "Cause should be the same instance supplied to the constructor");
    }

    /**
     * Group: Default behavior when cause is not set.
     * This is already covered by {@link #getCause_returnsNullWhenNoRootCauseProvided()},
     * but we keep an explicit test for clarity.
     */
    @Test
    void defaultCause_isNull() {
        ScanException ex = new ScanException("default");
        assertNull(ex.getCause(), "Newly created ScanException should have a null cause");
    }

    /**
     * Group: Cause set via direct field assignment.
     * Two scenarios: a non‑null Throwable and explicit null.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("directFieldAssignmentProvider")
    void causeSetViaDirectFieldAssignment(Throwable assignedCause, String description) {
        // given
        ScanException ex = new ScanException("direct assignment");
        // direct package‑private field access (same package as test class)
        ex.cause = assignedCause;
        // when
        Throwable result = ex.getCause();
        // then
        if (assignedCause == null) {
            assertNull(result, "When the cause field is set to null, getCause() must return null");
        } else {
            assertSame(assignedCause, result, "When the cause field is set to a non‑null Throwable, getCause() must return the exact same instance");
        }
    }

    /**
     * Group: Cause set to another ScanException (nested).
     */
    @Test
    void causeSetToAnotherScanException() {
        // given
        ScanException inner = new ScanException("inner");
        ScanException outer = new ScanException("outer");
        // direct assignment
        outer.cause = inner;
        // when
        Throwable result = outer.getCause();
        // then
        assertSame(inner, result, "The outer ScanException should return the nested ScanException as its cause");
    }

    /**
     * Group: Cause set to a RuntimeException.
     */
    @Test
    void causeSetToRuntimeException() {
        // given
        IllegalArgumentException runtimeEx = new IllegalArgumentException("bad");
        ScanException ex = new ScanException("runtime");
        ex.cause = runtimeEx;
        // when
        Throwable result = ex.getCause();
        // then
        assertSame(runtimeEx, result, "getCause() must return the RuntimeException instance that was assigned to the cause field");
    }

    /**
     * Group: Cause set to an Error.
     */
    @Test
    void causeSetToErrorInstance() {
        // given
        AssertionError error = new AssertionError("assert");
        ScanException ex = new ScanException("error");
        ex.cause = error;
        // when
        Throwable result = ex.getCause();
        // then
        assertSame(error, result, "getCause() must return the Error instance that was assigned to the cause field");
    }

    /**
     * Group: Self‑referential cause (circular reference).
     */
    @Test
    void causeSetToSelfReference() {
        // given
        ScanException ex = new ScanException("self");
        // circular reference
        ex.cause = ex;
        // when
        Throwable result = ex.getCause();
        // then
        assertSame(ex, result, "When the cause field references the ScanException itself, getCause() should return the same instance");
    }
}