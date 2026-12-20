package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextBase_toString_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that only initializes internal maps.
        context = new ContextBase();
    }

    @Test
    @DisplayName("toString() returns null when ContextBase is freshly created")
    void toStringReturnsNullForNewInstance() {
        assertNull(context.toString(), "A newly created ContextBase should have a null name, thus toString() must return null");
    }

    @Test
    @DisplayName("toString() reflects the name set via setName()")
    void toStringReflectsSetName() throws IllegalStateException {
        String expectedName = "myContext";
        context.setName(expectedName);
        assertEquals(expectedName, context.toString(), "toString() must return the name that was set via setName()");
        // also verify that getName() is consistent
        assertEquals(expectedName, context.getName(), "getName() should return the same value as toString()");
    }

    @Test
    @DisplayName("toString() remains unchanged after a failed rename attempt")
    void toStringUnchangedAfterFailedRename() {
        String initialName = "initial";
        context.setName(initialName);
        // Attempt to rename – this should throw IllegalStateException
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> context.setName("newName"), "Renaming an already‑named ContextBase must throw IllegalStateException");
        assertNotNull(thrown, "Exception should be thrown on illegal rename");
        // Verify that the name (and thus toString()) is still the original one
        assertEquals(initialName, context.toString(), "toString() must still return the original name after a failed rename");
    }
}
