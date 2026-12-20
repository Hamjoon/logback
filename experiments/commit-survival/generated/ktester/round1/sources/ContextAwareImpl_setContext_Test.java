package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_setContext_Test {

    private ContextAwareImpl contextAwareImpl;

    @Mock
    private Context // first mock context
    mockContext1;

    @Mock
    private Context // second mock context (different instance)
    mockContext2;

    private final Object origin = new Object();

    // Additional mocks required for the extended test matrix
    @Mock
    private Context mockContextA;

    @Mock
    private Context mockContextB;

    @Mock
    private Context mockContextC;

    @Mock
    private Context mockContextD;

    @Mock
    private Context mockContextE;

    @Mock
    private Context mockContextX;

    @Mock
    private Context mockContextY;

    @Mock
    private Context mockContextZ;

    @Mock
    private Context mockContextW;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with a null context so that setContext can be exercised.
        contextAwareImpl = new ContextAwareImpl(null, origin);
    }

    @Test
    @DisplayName("setContext should assign the context when it is initially null")
    void setContextWhenNull() {
        // given – contextAwareImpl already created with null context (setupBeforeEach)
        // when
        contextAwareImpl.setContext(mockContext1);
        // then
        assertSame(mockContext1, contextAwareImpl.getContext(), "The context should be set to the provided instance");
    }

    @Test
    @DisplayName("setContext should allow setting the same context instance again without error")
    void setContextSameInstanceNoException() {
        // given – context already set via the first call
        contextAwareImpl.setContext(mockContext1);
        assertSame(mockContext1, contextAwareImpl.getContext(), "Precondition: context should be set to mockContext1");
        // when / then – calling setContext with the same instance must not throw
        assertDoesNotThrow(() -> contextAwareImpl.setContext(mockContext1), "Setting the same context instance again should not throw");
        assertSame(mockContext1, contextAwareImpl.getContext(), "Context must remain unchanged after setting the same instance");
    }

    @Test
    @DisplayName("setContext should throw IllegalStateException when a different context is supplied")
    void setContextDifferentInstanceThrows() {
        // given – context already set to mockContext1
        contextAwareImpl.setContext(mockContext1);
        assertSame(mockContext1, contextAwareImpl.getContext(), "Precondition: context should be set to mockContext1");
        // when / then – supplying a different context must result in IllegalStateException
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> contextAwareImpl.setContext(mockContext2), "Setting a different context should throw IllegalStateException");
        assertEquals("Context has been already set", exception.getMessage(), "Exception message should match the contract");
    }

    @Test
    @DisplayName("Initial context assignment with mockContextA")
    void initialContextAssignment() {
        // when
        contextAwareImpl.setContext(mockContextA);
        // then
        assertSame(mockContextA, contextAwareImpl.getContext(), "Context should be set to mockContextA without throwing");
    }

    @Test
    @DisplayName("Re‑assigning the same context (mockContextB) does not throw")
    void reassignSameContext() {
        // given
        contextAwareImpl.setContext(mockContextB);
        assertSame(mockContextB, contextAwareImpl.getContext(), "Precondition: context should be mockContextB");
        // when / then
        assertDoesNotThrow(() -> contextAwareImpl.setContext(mockContextB), "Re‑assigning the same instance must not throw");
        assertSame(mockContextB, contextAwareImpl.getContext(), "Context must stay as mockContextB");
    }

    @Test
    @DisplayName("Attempt to change to a different context (C → D) throws")
    void changeToDifferentContextThrows() {
        // given
        contextAwareImpl.setContext(mockContextC);
        assertSame(mockContextC, contextAwareImpl.getContext(), "Precondition: context should be mockContextC");
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAwareImpl.setContext(mockContextD), "Changing to a different context must throw");
        assertEquals("Context has been already set", ex.getMessage(), "Exception message must be as specified");
    }

    @Test
    @DisplayName("Verification of getContext after successful set (mockContextE)")
    void getContextAfterSuccessfulSet() {
        // when
        contextAwareImpl.setContext(mockContextE);
        // then
        assertSame(mockContextE, contextAwareImpl.getContext(), "getContext() must return the instance supplied to setContext");
    }

    @Test
    @DisplayName("Assign null context initially – should succeed and keep null")
    void assignNullContextInitially() {
        // when
        assertDoesNotThrow(() -> contextAwareImpl.setContext(null), "Calling setContext(null) when internal context is null must not throw");
        // then
        assertNull(contextAwareImpl.getContext(), "Internal context should remain null after assigning null");
    }

    @Test
    @DisplayName("Assign null context after a non‑null context has been set – should throw")
    void assignNullAfterNonNullThrows() {
        // given
        contextAwareImpl.setContext(mockContextX);
        assertSame(mockContextX, contextAwareImpl.getContext(), "Precondition: context should be mockContextX");
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAwareImpl.setContext(null), "Setting null after a non‑null context must throw");
        assertEquals("Context has been already set", ex.getMessage(), "Exception message must match contract");
        // ensure original context is unchanged
        assertSame(mockContextX, contextAwareImpl.getContext(), "Original context must remain unchanged after exception");
    }

    @Test
    @DisplayName("Exception does not alter existing context (Y → Z)")
    void exceptionDoesNotAlterExistingContext() {
        // given
        contextAwareImpl.setContext(mockContextY);
        assertSame(mockContextY, contextAwareImpl.getContext(), "Precondition: context should be mockContextY");
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAwareImpl.setContext(mockContextZ), "Providing a different context must throw");
        assertEquals("Context has been already set", ex.getMessage(), "Exception message must be correct");
        // then – original context must still be mockContextY
        assertSame(mockContextY, contextAwareImpl.getContext(), "Context must remain mockContextY after exception");
    }

    @Test
    @DisplayName("Repeated null assignment – two consecutive nulls are allowed")
    void repeatedNullAssignment() {
        // first null assignment
        assertDoesNotThrow(() -> contextAwareImpl.setContext(null), "First null assignment should not throw");
        assertNull(contextAwareImpl.getContext(), "Context should be null after first assignment");
        // second null assignment (same reference)
        assertDoesNotThrow(() -> contextAwareImpl.setContext(null), "Second null assignment (same reference) should not throw");
        assertNull(contextAwareImpl.getContext(), "Context should remain null after second assignment");
    }

    @Test
    @DisplayName("Set after null then re‑assign same non‑null context (W)")
    void setAfterNullThenReassignSameNonNull() {
        // first call with null
        assertDoesNotThrow(() -> contextAwareImpl.setContext(null), "Initial null assignment must not throw");
        assertNull(contextAwareImpl.getContext(), "Context should be null after first call");
        // second call with non‑null W
        assertDoesNotThrow(() -> contextAwareImpl.setContext(mockContextW), "Assigning a non‑null context after null must not throw");
        assertSame(mockContextW, contextAwareImpl.getContext(), "Context should now be mockContextW");
        // third call with the same non‑null W
        assertDoesNotThrow(() -> contextAwareImpl.setContext(mockContextW), "Re‑assigning the same non‑null context must not throw");
        assertSame(mockContextW, contextAwareImpl.getContext(), "Context must stay as mockContextW after third call");
    }
}
