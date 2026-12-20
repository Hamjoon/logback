package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ContextBase_getName_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that only initializes internal maps.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance to help GC and avoid accidental reuse.
        context = null;
    }

    @Test
    void getNameReturnsNullWhenNotSet() {
        assertNull(context.getName(), "Context name should be null before any call to setName()");
    }

    @Test
    void getNameReturnsValueAfterSetName() throws IllegalStateException {
        String expected = "myContext";
        context.setName(expected);
        assertEquals(expected, context.getName(), "Context name should match the value provided to setName()");
    }

    @Test
    void getNameBecomesNullAfterReset() throws IllegalStateException {
        // Set a name first
        context.setName("tempName");
        assertNotNull(context.getName(), "Name should be set before reset");
        // Reset clears the name (reset() clears property and object maps, and also the name)
        context.reset();
        assertNull(context.getName(), "Context name should be null after reset()");
    }

    @Test
    void getNameMatchesContextNameProperty() throws IllegalStateException {
        String name = "propName";
        context.setName(name);
        // The property map is automatically updated by setName()
        assertEquals(name, context.getProperty(CoreConstants.CONTEXT_NAME_KEY), "Property CONTEXT_NAME_KEY should reflect the context name");
        // Directly verify that getName returns the same value
        assertEquals(name, context.getName(), "getName() should return the same value stored in the property map");
    }

    @Test
    void getNameReturnsEmptyStringWhenSetToEmpty() throws IllegalStateException {
        // Setting the name to an empty string is allowed.
        context.setName("");
        assertEquals("", context.getName(), "When setName(\"\") is called, getName() must return an empty string, not null");
    }

    @Test
    void setNameAfterStartThrowsIllegalStateException() throws IllegalStateException {
        // 1. Set an initial name before the context is started.
        String initialName = "PreStart";
        context.setName(initialName);
        // 2. Start the context. After start() the name becomes immutable.
        context.start();
        // 3. Attempt to change the name – an IllegalStateException is expected.
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> context.setName("AfterStart"), "Calling setName() after the context has been started must throw IllegalStateException");
        // 4. Verify the exception message mentions the existing name (implementation detail, optional).
        assertTrue(thrown.getMessage().contains(initialName), "Exception message should contain the existing context name");
        // 5. Ensure the original name is still intact.
        assertEquals(initialName, context.getName(), "The context name must remain unchanged after the failed setName() attempt");
    }
}
