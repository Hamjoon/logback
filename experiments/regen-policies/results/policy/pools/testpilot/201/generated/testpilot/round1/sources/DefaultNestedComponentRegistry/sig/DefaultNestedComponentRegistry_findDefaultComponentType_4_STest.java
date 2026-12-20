package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultNestedComponentRegistry#findDefaultComponentType(Class, String)}.
 */
public class DefaultNestedComponentRegistry_findDefaultComponentType_4_STest {

    // Dummy host and component types used only for this test.
    private static class DummyHost {}
    private static class DummyComponent {}

    @Test
    public void testFindDefaultComponentType() throws Exception {
        // Create a fresh registry instance.
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // --------------------------------------------------------------------
        // 1. Verify that a lookup for an unknown host/property returns null.
        // --------------------------------------------------------------------
        Class<?> unknownResult = registry.findDefaultComponentType(String.class, "unknownProperty");
        assertNull("Expected null for an unknown host/property combination", unknownResult);

        // --------------------------------------------------------------------
        // 2. Inject a synthetic mapping via reflection and verify that the
        //    registry returns the expected component type.
        // --------------------------------------------------------------------
        // Access the private map that holds the default component registrations.
        Field mapField = DefaultNestedComponentRegistry.class.getDeclaredField("defaultComponentMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Class<?>>> outerMap =
                (Map<Class<?>, Map<String, Class<?>>>) mapField.get(registry);

        // Prepare the inner map for our DummyHost class.
        Map<String, Class<?>> innerMap = new HashMap<>();
        innerMap.put("dummyProperty", DummyComponent.class);
        outerMap.put(DummyHost.class, innerMap);

        // Perform the lookup for the injected mapping.
        Class<?> found = registry.findDefaultComponentType(DummyHost.class, "dummyProperty");
        assertNotNull("Expected a non‑null result after injecting a mapping", found);
        assertEquals("The returned component type should match the injected class",
                DummyComponent.class, found);
    }
}
