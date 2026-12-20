package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DefaultNestedComponentRegistry#findDefaultComponentType(Class, String)}.
 */
public class DefaultNestedComponentRegistry_findDefaultComponentType_4_STest {

    // Dummy host and component types used only for this test.
    private static class DummyHost {}
    private static class DummyComponent {}

    @Test
    public void testFindDefaultComponentType() {
        // Create a fresh registry instance.
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // --------------------------------------------------------------------
        // 1. Verify that a lookup for an unknown host/property returns null.
        // --------------------------------------------------------------------
        Class<?> unknownResult = registry.findDefaultComponentType(String.class, "unknownProperty");
        assertNull("Expected null for an unknown host/property combination", unknownResult);

        // --------------------------------------------------------------------
        // 2. Register a synthetic mapping via the public API and verify that the
        //    registry returns the expected component type.
        // --------------------------------------------------------------------
        // Use the public registration method instead of reflection.
        registry.registerDefaultComponent(DummyHost.class, "dummyProperty", DummyComponent.class);

        // Perform the lookup for the registered mapping.
        Class<?> found = registry.findDefaultComponentType(DummyHost.class, "dummyProperty");
        assertNotNull("Expected a non‑null result after registering a mapping", found);
        assertEquals("The returned component type should match the registered class",
                DummyComponent.class, found);
    }
}
