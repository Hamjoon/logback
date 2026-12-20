package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests the {@code add(Class<?>, String, Class<?>)} method of
 * {@link DefaultNestedComponentRegistry}.
 *
 * The method stores the component class in two internal maps:
 * <ul>
 *   <li>{@code defaultComponentMap} keyed by a {@code HostClassAndPropertyDouble}
 *       that lower‑cases the property name.</li>
 *   <li>{@code tagToClassMap} keyed by the original property name (case‑sensitive).</li>
 * </ul>
 * This test uses reflection to inspect those private maps and verifies that the
 * entries are created as expected.  It does **not** rely on the exact name of the
 * inner key class, making the test robust against future refactorings.
 */
public class DefaultNestedComponentRegistry_add_2_SBTest {

    @Test
    public void testAdd() throws Exception {
        // -------------------------------------------------
        // Arrange
        // -------------------------------------------------
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        Class<?> hostClass = String.class;
        String propertyName = "MyTag";
        Class<?> componentClass = Integer.class;

        // -------------------------------------------------
        // Act
        // -------------------------------------------------
        registry.add(hostClass, propertyName, componentClass);

        // -------------------------------------------------
        // Verify defaultComponentMap (key uses lower‑cased property name)
        // -------------------------------------------------
        Field defaultMapField = DefaultNestedComponentRegistry.class
                .getDeclaredField("defaultComponentMap");
        defaultMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Class<?>> defaultMap = (Map<Object, Class<?>>) defaultMapField.get(registry);
        assertEquals("defaultComponentMap should contain exactly one entry", 1, defaultMap.size());

        // Retrieve the sole key instance from the map
        Object key = defaultMap.keySet().iterator().next();

        // The key class is a private inner class; we inspect its fields via reflection
        Field hostClassField = key.getClass().getDeclaredField("hostClass");
        hostClassField.setAccessible(true);
        assertEquals("Key's host class should match the supplied host class",
                hostClass, hostClassField.get(key));

        Field propertyField = key.getClass().getDeclaredField("propertyName");
        propertyField.setAccessible(true);
        assertEquals("Key's property name should be lower‑cased",
                propertyName.toLowerCase(), propertyField.get(key));

        // Verify the map value
        assertEquals("defaultComponentMap should map the key to the component class",
                componentClass, defaultMap.get(key));

        // -------------------------------------------------
        // Verify tagToClassMap (key is the original property name)
        // -------------------------------------------------
        Field tagMapField = DefaultNestedComponentRegistry.class
                .getDeclaredField("tagToClassMap");
        tagMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> tagMap = (Map<String, Class<?>>) tagMapField.get(registry);
        assertEquals("tagToClassMap should contain exactly one entry", 1, tagMap.size());
        assertTrue("tagToClassMap should contain the original property name as key",
                tagMap.containsKey(propertyName));
        assertEquals("tagToClassMap should map the property name to the component class",
                componentClass, tagMap.get(propertyName));
    }
}
