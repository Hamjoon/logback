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
     * Simple mutable {@link Context} implementation used to verify that
     * {@code getContext()} returns the internal reference (no defensive copy).
     */
    private static class MutableContext extends ContextBase {
        // No extra code needed – we rely on ContextBase's mutability (except for the name restriction).
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor – it sets declaredOrigin to “this”.
        contextAwareBase = new ContextAwareBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference to help GC and avoid accidental reuse.
        contextAwareBase = null;
    }

    @Test
    @DisplayName("getContext() returns null when no context has been set")
    void getContext_returnsNullWhenNotSet() {
        // WHEN
        Context result = contextAwareBase.getContext();
        // THEN
        assertNull(result, "Context should be null before setContext is called");
    }

    @Test
    @DisplayName("getContext() returns the Context that was set via setContext")
    void getContext_returnsContextSetBySetter() {
        // GIVEN
        contextAwareBase.setContext(mockContext);
        // WHEN
        Context result = contextAwareBase.getContext();
        // THEN
        assertNotNull(result, "Context should not be null after setContext");
        assertSame(mockContext, result, "getContext should return the exact instance passed to setContext");
    }

    @Test
    @DisplayName("getContext() returns null after setContext(null) is called")
    void getContext_returnsNullAfterExplicitNullSet() {
        // GIVEN: first set a non‑null context to ensure the previous value is cleared
        contextAwareBase.setContext(mockContext);
        assertNotNull(contextAwareBase.getContext(), "Precondition: context should be non‑null before setting null");
        // WHEN: explicitly set null
        contextAwareBase.setContext(null);
        // THEN
        assertNull(contextAwareBase.getContext(), "Context should be null after setContext(null) overrides previous value");
    }

    @Test
    @DisplayName("getContext() returns mutable Context reference reflecting external modifications")
    void getContext_returnsMutableContextReference() {
        // GIVEN: a mutable Context implementation (ContextBase)
        MutableContext mutableContext = new MutableContext();
        // We do NOT set the name because ContextBase already has a default name
        // and attempting to change it would raise an IllegalStateException.
        contextAwareBase.setContext(mutableContext);
        // Verify initial state through getContext()
        Context firstRetrieval = contextAwareBase.getContext();
        assertSame(mutableContext, firstRetrieval, "Initial retrieval should return the same mutable Context instance");
        // WHEN: modify the Context via the reference obtained from getContext()
        // arbitrary mutable operation
        mutableContext.putObject("key", "value");
        // allowed because name has not been set yet
        mutableContext.setName("newName");
        // THEN: subsequent calls to getContext() must reflect the modification
        Context secondRetrieval = contextAwareBase.getContext();
        assertSame(mutableContext, secondRetrieval, "Subsequent retrieval should still return the same instance");
        assertEquals("newName", mutableContext.getName(), "Modification performed on the returned Context should be visible on later calls");
        assertEquals("value", mutableContext.getObject("key"), "Object stored in the mutable Context should be retrievable");
    }

    @Test
    @DisplayName("setContext(null) after a non‑null context throws IllegalStateException")
    void setContext_nullAfterNonNull_throws() {
        // GIVEN: first set a non‑null context
        contextAwareBase.setContext(mockContext);
        assertNotNull(contextAwareBase.getContext(), "Precondition: context should be non‑null before attempting to set null");
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> contextAwareBase.setContext(null), "Setting a null context after a non‑null one must fail");
        assertTrue(ex.getMessage().contains("Context has been already set"));
    }
}
