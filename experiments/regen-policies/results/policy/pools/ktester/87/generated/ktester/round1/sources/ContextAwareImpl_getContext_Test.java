package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_getContext_Test {

    /**
     * The instance under test.
     */
    private ContextAwareImpl contextAwareImpl;

    /**
     * Mocked Context that will be supplied to the constructor.
     */
    @Mock
    private Context initialContext;

    /**
     * Another mock used to verify the behaviour of {@code setContext}.
     */
    @Mock
    private Context anotherContext;

    /**
     * A third mock for the “change context” scenario.
     */
    @Mock
    private Context thirdContext;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor requires a Context and an origin object.
        // We use a simple String as the origin – its concrete type is irrelevant.
        contextAwareImpl = new ContextAwareImpl(initialContext, "test-origin");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mocks to avoid cross‑test interference.
        reset(initialContext, anotherContext);
        // Ensure a clean state for every test method.
        reset(initialContext, anotherContext, thirdContext);
    }

    @Test
    @DisplayName("getContext() returns the Context supplied via constructor")
    void getContext_returnsConstructorContext() {
        // When
        contextAwareImpl = new ContextAwareImpl(initialContext, "test-origin");
        Context result = contextAwareImpl.getContext();
        // Then
        assertSame(initialContext, result, "The Context returned by getContext() should be the same instance that was passed to the constructor.");
    }

    @Test
    @DisplayName("getContext() reflects a Context set via setContext()")
    void getContext_reflectsContextAfterSet() {
        // Given
        contextAwareImpl = new ContextAwareImpl(initialContext, "test-origin");
        contextAwareImpl.setContext(anotherContext);
        // When
        Context result = contextAwareImpl.getContext();
        // Then
        assertSame(anotherContext, result, "After calling setContext(), getContext() should return the newly set Context instance.");
    }

    @Test
    @DisplayName("When no Context is supplied to the constructor and setContext() is never called, getContext() returns null")
    void getContext_returnsNullWhenNeverSet() {
        // Given: a ContextAwareImpl created with a null constructor argument
        contextAwareImpl = new ContextAwareImpl(null, "origin");
        // When
        Context result = contextAwareImpl.getContext();
        // Then
        assertNull(result, "Expected getContext() to return null when the instance is created without a Context and setContext() has not been invoked.");
    }

    @Test
    @DisplayName("After setContext(non‑null) the same Context instance is returned")
    void getContext_returnsContextAfterSet() {
        // Given
        contextAwareImpl = new ContextAwareImpl(null, "origin");
        contextAwareImpl.setContext(initialContext);
        // When
        Context result = contextAwareImpl.getContext();
        // Then
        assertSame(initialContext, result, "getContext() should return the exact Context instance that was passed to setContext().");
    }

    @Test
    @DisplayName("A second setContext() call overrides the previous Context")
    void getContext_reflectsChangedContext() {
        // Given
        contextAwareImpl = new ContextAwareImpl(null, "origin");
        // first assignment
        contextAwareImpl.setContext(initialContext);
        // second assignment
        contextAwareImpl.setContext(anotherContext);
        // When
        Context result = contextAwareImpl.getContext();
        // Then
        assertSame(anotherContext, result, "After a second call to setContext(), getContext() must reflect the newly set Context.");
    }

    @Test
    @DisplayName("Explicit setContext(null) results in getContext() returning null")
    void getContext_returnsNullAfterExplicitNullSet() {
        // Given
        // start with a non‑null context
        contextAwareImpl = new ContextAwareImpl(initialContext, "origin");
        // explicitly clear it
        contextAwareImpl.setContext(null);
        // When
        Context result = contextAwareImpl.getContext();
        // Then
        assertNull(result, "Calling setContext(null) should cause getContext() to return null.");
    }
}
