package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_getContext_Test {

    /**
     * Instance of the class under test.
     */
    private ContextAwareBase contextAwareBase;

    /**
     * Mocked Context that will be injected via {@code setContext}.
     */
    @Mock
    private Context mockContext;

    /**
     * Minimal stub implementation of {@link Context}. All methods are
     * inherited from {@link ContextBase} which already provides no‑op
     * implementations suitable for the unit tests.
     */
    private static class SimpleContext extends ContextBase {
        // No additional behaviour required for the tests.
    }

    /**
     * Extension of {@link SimpleContext} that carries a mutable property.
     * Used to verify that {@code getContext()} returns the same reference
     * and thus reflects external state changes.
     */
    private static class MutableStubContext extends SimpleContext {

        private String value;

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    /**
     * Custom subclass of {@link SimpleContext} to test that a subclass
     * instance is returned unchanged.
     */
    private static class MyContext extends SimpleContext {
        // No additional behaviour – the class existence is enough.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor – it sets declaredOrigin to “this”.
        contextAwareBase = new ContextAwareBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference to help GC; not strictly required.
        contextAwareBase = null;
    }

    @Test
    @DisplayName("getContext() returns null when no context has been set")
    void getContext_ReturnsNull_IfNotSet() {
        // When
        Context result = contextAwareBase.getContext();
        // Then
        assertNull(result, "Context should be null before any call to setContext()");
    }

    @Test
    @DisplayName("getContext() returns the Context instance that was set via setContext()")
    void getContext_ReturnsPreviouslySetContext() {
        // Given
        contextAwareBase.setContext(mockContext);
        // When
        Context result = contextAwareBase.getContext();
        // Then
        assertNotNull(result, "Context should not be null after setContext()");
        assertSame(mockContext, result, "getContext() must return the exact instance passed to setContext()");
    }

    @Test
    @DisplayName("setContext(null) clears the previously set context")
    void setContext_NullClearsExistingContext() {
        // Given a non‑null context first
        contextAwareBase.setContext(mockContext);
        assertNotNull(contextAwareBase.getContext(), "Pre‑condition: context must be set");
        // When we clear it
        contextAwareBase.setContext(null);
        // Then the getter should return null
        assertNull(contextAwareBase.getContext(), "Context should be null after setContext(null)");
    }

    @Test
    @DisplayName("setContext() replacement with a different instance")
    void setContext_ReplacementWithDifferentInstance() {
        // First context
        Context firstCtx = mockContext;
        // Second context – a distinct mock
        Context secondCtx = org.mockito.Mockito.mock(Context.class);
        // Set first, then second
        contextAwareBase.setContext(firstCtx);
        contextAwareBase.setContext(secondCtx);
        // Expect the second instance to be returned
        Context result = contextAwareBase.getContext();
        assertSame(secondCtx, result, "After replacement, getContext() must return the newest Context");
        assertNotSame(firstCtx, result, "The original Context must no longer be returned");
    }

    @Test
    @DisplayName("Repeated setContext() with the same instance does not change the reference")
    void setContext_RepeatedWithSameInstance() {
        // Set the same mock twice
        contextAwareBase.setContext(mockContext);
        contextAwareBase.setContext(mockContext);
        // Verify that the reference is still the same
        Context result = contextAwareBase.getContext();
        assertSame(mockContext, result, "Repeated assignment of the same instance must keep the reference unchanged");
    }

    @Test
    @DisplayName("Context reference reflects external mutation")
    void getContext_ReflectsExternalMutation() {
        // Create a mutable stub Context
        MutableStubContext mutableCtx = new MutableStubContext();
        mutableCtx.setValue("initial");
        // Inject it
        contextAwareBase.setContext(mutableCtx);
        // Mutate the stub after injection
        mutableCtx.setValue("modified");
        // Retrieve via getContext() and verify the mutation is visible
        Context retrieved = contextAwareBase.getContext();
        assertTrue(retrieved instanceof MutableStubContext, "Returned Context should be the mutable stub");
        assertEquals("modified", ((MutableStubContext) retrieved).getValue(), "Mutations on the original Context instance must be observable through getContext()");
    }

    @Test
    @DisplayName("Independent contexts across multiple ContextAwareBase instances")
    void independentContexts_MultipleInstances() {
        // First instance with its own mock
        ContextAwareBase first = new ContextAwareBase();
        Context firstCtx = org.mockito.Mockito.mock(Context.class);
        first.setContext(firstCtx);
        // Second instance with a different mock
        ContextAwareBase second = new ContextAwareBase();
        Context secondCtx = org.mockito.Mockito.mock(Context.class);
        second.setContext(secondCtx);
        // Verify each instance returns its own Context
        assertSame(firstCtx, first.getContext(), "First instance must return its own Context");
        assertSame(secondCtx, second.getContext(), "Second instance must return its own Context");
        assertNotSame(first.getContext(), second.getContext(), "Contexts of different instances must not be shared");
    }

    @Test
    @DisplayName("Context set to a subclass implementation is returned unchanged")
    void getContext_SubclassImplementationReturned() {
        // Custom subclass of Context
        MyContext subclassCtx = new MyContext();
        // Inject the subclass instance
        contextAwareBase.setContext(subclassCtx);
        // Retrieve and verify runtime type
        Context result = contextAwareBase.getContext();
        assertSame(subclassCtx, result, "The exact subclass instance must be returned");
        assertTrue(result instanceof MyContext, "Returned Context should be an instance of MyContext");
    }
}
