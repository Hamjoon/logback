package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link DefaultNestedComponentRegistry#duplicate(DefaultNestedComponentRegistry)}.
 *
 * The original test used non‑existent {@code register} and {@code getComponentClass}
 * methods.  The current {@code DefaultNestedComponentRegistry} implementation stores
 * its data in a private {@code Map<String,Class<?>>} called {@code componentMap}.
 * This test now manipulates that map via reflection, which works regardless of the
 * public API surface of the class.
 */
public class DefaultNestedComponentRegistry_duplicate_1_STest {

    // Simple dummy component classes used for registration
    public static class ComponentA {}
    public static class ComponentB {}

    /**
     * Helper that puts a (key, class) entry into the registry's internal map.
     */
    private static void register(DefaultNestedComponentRegistry registry,
                                 String key,
                                 Class<?> componentClass) throws Exception {
        Field mapField = DefaultNestedComponentRegistry.class.getDeclaredField("componentMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> map = (Map<String, Class<?>>) mapField.get(registry);
        map.put(key, componentClass);
    }

    /**
     * Helper that reads a component class from the registry's internal map.
     * Returns {@code null} if the key is not present.
     */
    private static Class<?> getComponentClass(DefaultNestedComponentRegistry registry,
                                              String key) throws Exception {
        Field mapField = DefaultNestedComponentRegistry.class.getDeclaredField("componentMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> map = (Map<String, Class<?>>) mapField.get(registry);
        return map.get(key);
    }

    @Test
    public void testDuplicate() throws Exception {
        // Create two independent registries
        DefaultNestedComponentRegistry registry1 = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry registry2 = new DefaultNestedComponentRegistry();

        // Register distinct components in each registry using reflection
        register(registry1, "compA", ComponentA.class);
        register(registry2, "compB", ComponentB.class);

        // Verify initial state
        assertEquals(ComponentA.class, getComponentClass(registry1, "compA"));
        assertNull(getComponentClass(registry1, "compB"));
        assertEquals(ComponentB.class, getComponentClass(registry2, "compB"));
        assertNull(getComponentClass(registry2, "compA"));

        // Perform the duplicate (merge) operation
        registry1.duplicate(registry2);

        // After duplication, registry1 should contain both components
        assertEquals(ComponentA.class, getComponentClass(registry1, "compA"));
        assertEquals(ComponentB.class, getComponentClass(registry1, "compB"));

        // registry2 must remain unchanged
        assertEquals(ComponentB.class, getComponentClass(registry2, "compB"));
        assertNull(getComponentClass(registry2, "compA"));
    }
}
