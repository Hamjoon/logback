package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_setContext_Test {

    private ContextAwareImpl contextAwareImpl;

    @Mock
    private Context mockContext1;

    @Mock
    private Context mockContext2;

    @Mock
    private Context mockContextA;

    @Mock
    private Context mockContextB;

    @Mock
    private Context // a different reference that could be equal in state
    mockContextAClone;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor allows a null initial context; we pass null so that setContext can be exercised.
        contextAwareImpl = new ContextAwareImpl(null, new Object());
        // Mockito will initialise the @Mock fields (mockContext1, mockContext2) automatically.
    }

    private static Stream<Arguments> nullRepeatedProvider() {
        return Stream.of(// first call
        Arguments.of(1), // second call
        Arguments.of(2));
    }

    @Test
    @DisplayName("setContext should assign the context when it is initially null")
    void setContext_assignsWhenNull() {
        // given
        // mockContext1 is already created by @Mock
        // when
        contextAwareImpl.setContext(mockContext1);
        // then
        assertSame(mockContext1, contextAwareImpl.getContext(), "The context should be set to the provided instance when it was previously null");
    }

    @Test
    @DisplayName("setContext should ignore setting the same context again")
    void setContext_ignoresSameInstance() {
        // given
        contextAwareImpl.setContext(mockContext1);
        // when / then
        assertDoesNotThrow(() -> contextAwareImpl.setContext(mockContext1), "Setting the same Context instance again must not throw");
        assertSame(mockContext1, contextAwareImpl.getContext(), "The context should remain unchanged after setting the same instance");
    }

    @Test
    @DisplayName("setContext should throw IllegalStateException when a different context is set")
    void setContext_throwsWhenDifferentInstance() {
        // given
        contextAwareImpl.setContext(mockContext1);
        // when / then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> contextAwareImpl.setContext(mockContext2), "Setting a different Context instance should raise IllegalStateException");
        assertEquals("Context has been already set", exception.getMessage(), "Exception message should match the contract");
    }

    @Test
    @DisplayName("setContext should accept null when internal context is null")
    void setContext_acceptsNullWhenInitiallyNull() {
        // when
        assertDoesNotThrow(() -> contextAwareImpl.setContext(null), "First call with null should not throw");
        // then
        assertNull(contextAwareImpl.getContext(), "Internal context should remain null after setting null");
    }

    @ParameterizedTest(name = "{index}: setContext(null) called {0} time(s) on null context")
    @MethodSource("nullRepeatedProvider")
    @DisplayName("setContext should tolerate repeated null assignments")
    void setContext_repeatedNullAssignments(int callCount) {
        // Perform the null assignment the specified number of times
        for (int i = 0; i < callCount; i++) {
            assertDoesNotThrow(() -> contextAwareImpl.setContext(null), "Repeated null assignment must not throw");
        }
        // Verify that the internal context is still null
        assertNull(contextAwareImpl.getContext(), "Internal context should stay null after repeated null assignments");
    }

    @Test
    @DisplayName("setContext(null) then setContext(non‑null) should replace null with the new instance")
    void setContext_nullThenNonNull_replacesNull() {
        // first call with null
        assertDoesNotThrow(() -> contextAwareImpl.setContext(null), "Setting null when internal context is null must not throw");
        // second call with a real context
        assertDoesNotThrow(() -> contextAwareImpl.setContext(mockContextA), "Setting a non‑null Context after null should succeed");
        // final state
        assertSame(mockContextA, contextAwareImpl.getContext(), "Internal context should be the non‑null instance after replacement");
    }

    @Test
    @DisplayName("setContext(non‑null) then setContext(null) should throw IllegalStateException")
    void setContext_nonNullThenNull_throws() {
        // establish a non‑null context first
        contextAwareImpl.setContext(mockContextA);
        assertSame(mockContextA, contextAwareImpl.getContext(), "Pre‑condition: context should be mockContextA");
        // attempt to replace it with null
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAwareImpl.setContext(null), "Replacing a non‑null context with null must throw");
        assertEquals("Context has been already set", ex.getMessage(), "Exception message must match the implementation contract");
        // ensure original context is untouched
        assertSame(mockContextA, contextAwareImpl.getContext(), "Original context must remain unchanged after exception");
    }

    @Test
    @DisplayName("setContext should keep original context after IllegalStateException")
    void setContext_unchangedAfterException() {
        // set initial context
        contextAwareImpl.setContext(mockContextA);
        assertSame(mockContextA, contextAwareImpl.getContext(), "Pre‑condition: context should be mockContextA");
        // attempt illegal change
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAwareImpl.setContext(mockContextB), "Changing to a different context must throw");
        assertEquals("Context has been already set", ex.getMessage());
        // verify original context is still present
        assertSame(mockContextA, contextAwareImpl.getContext(), "Context must remain mockContextA after exception");
    }

    @Test
    @DisplayName("setContext should treat equal‑but‑different reference as different and throw")
    void setContext_equalButDifferentReference_throws() {
        // Assume mockContextA and mockContextAClone are equal in state but not the same reference.
        // The implementation uses reference comparison, so this must fail.
        // set the first context
        contextAwareImpl.setContext(mockContextA);
        assertSame(mockContextA, contextAwareImpl.getContext(), "Pre‑condition: context should be mockContextA");
        // attempt to set a different object that could be equal
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAwareImpl.setContext(mockContextAClone), "Different reference (even if equal) must cause IllegalStateException");
        assertEquals("Context has been already set", ex.getMessage());
        // original context must stay unchanged
        assertSame(mockContextA, contextAwareImpl.getContext(), "Context should remain the original mockContextA");
    }
}
