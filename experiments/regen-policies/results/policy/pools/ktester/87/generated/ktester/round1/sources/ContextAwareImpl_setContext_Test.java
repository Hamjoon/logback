package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_setContext_Test {

    /**
     * The class under test.
     */
    private ContextAwareImpl contextAware;

    /**
     * Mocked Context instances used in the tests.
     */
    @Mock
    private Context firstContext;

    @Mock
    private Context secondContext;

    /**
     * A dummy origin object – the concrete type is irrelevant for the tests.
     */
    private static final Object ORIGIN = new Object();

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with a *null* context so that the
        // first call to setContext() exercises the "context == null" branch.
        contextAware = new ContextAwareImpl(null, ORIGIN);
    }

    @Test
    @DisplayName("setContext assigns the context when it was previously null")
    void setContext_assignsWhenNull() {
        // given – the instance is already created in setupBeforeEach()
        // when
        contextAware.setContext(firstContext);
        // then
        assertSame(firstContext, contextAware.getContext(), "The context should be stored after the first setContext call");
    }

    @Test
    @DisplayName("setContext does nothing when called with the same context")
    void setContext_noOpWhenSameContext() {
        // given – first assign a context
        contextAware.setContext(firstContext);
        // when – call setContext again with the *same* instance
        assertDoesNotThrow(() -> contextAware.setContext(firstContext), "Calling setContext with the same Context should not throw");
        // then – the stored context must still be the original one
        assertSame(firstContext, contextAware.getContext(), "The stored context must remain unchanged");
    }

    @Test
    @DisplayName("setContext throws IllegalStateException when a different context is set")
    void setContext_throwsWhenDifferentContext() {
        // given – initialise with a first context
        contextAware.setContext(firstContext);
        // when / then – setting a *different* context must fail
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAware.setContext(secondContext), "Setting a different Context after one has been set must throw");
        assertEquals("Context has been already set", ex.getMessage(), "Exception message should match the implementation contract");
    }

    @Test
    @DisplayName("setContext accepts null as the first context value")
    void setContext_acceptsNullInitially() {
        // when – first call with null (no exception expected)
        assertDoesNotThrow(() -> contextAware.setContext(null), "Setting a null Context for the first time should not throw");
        // then – the stored context must be null
        assertNull(contextAware.getContext(), "The stored context should be null after assigning null");
    }

    @Test
    @DisplayName("setContext allows transition from null to a non‑null context")
    void setContext_nullThenNonNull_isAllowed() {
        // given – first assign null
        contextAware.setContext(null);
        // when – assign a non‑null context afterwards
        assertDoesNotThrow(() -> contextAware.setContext(secondContext), "Transitioning from null to a non‑null Context should be allowed");
        // then – the stored context must be the newly assigned one
        assertSame(secondContext, contextAware.getContext(), "The context should be updated to the non‑null instance");
    }

    @Test
    @DisplayName("setContext throws IllegalStateException when a non‑null context is followed by null")
    void setContext_nonNullThenNull_throws() {
        // given – first assign a non‑null context
        contextAware.setContext(firstContext);
        // when / then – attempting to set null afterwards must fail
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAware.setContext(null), "Changing a non‑null Context to null must throw");
        assertEquals("Context has been already set", ex.getMessage(), "Exception message should match the implementation contract");
    }
}
