package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link DefaultNestedComponentRegistry#add(Class, String, Class)}.
 */
public class DefaultNestedComponentRegistry_add_2_SBTest {

    @Test
    public void testAdd() throws Exception {
        // Arrange
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        Class<?> hostClass = String.class;
        String propertyName = "MyTag";
        Class<?> componentClass = Integer.class;

        // Act
        registry.add(hostClass, propertyName, componentClass);

        // Access the private maps via reflection
        Field defaultMapField = DefaultNestedComponentRegistry.class.getDeclaredField("defaultComponentMap");
        defaultMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Class<?>> defaultComponentMap = (Map<Object, Class<?>>) defaultMapField.get(registry);

        Field tagMapField = DefaultNestedComponentRegistry.class.getDeclaredField("tagToClassMap");
        tagMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> tagToClassMap = (Map<String, Class<?>>) tagMapField.get(registry);

        // -----------------------------------------------------------------
        // Obtain the private static inner class HostClassAndPropertyDouble
        // -----------------------------------------------------------------
        Class<?> keyClass = null;
        for (Class<?> inner : DefaultNestedComponentRegistry.class.getDeclaredClasses()) {
            if ("HostClassAndPropertyDouble".equals(inner.getSimpleName())) {
                keyClass = inner;
                break;
            }
        }
        assertNotNull("HostClassAndPropertyDouble inner class should exist", keyClass);
        Constructor<?> ctor = keyClass.getDeclaredConstructor(Class.class, String.class);
        ctor.setAccessible(true);

        // Build the expected key for defaultComponentMap (property name lower‑cased)
        Object expectedKey = ctor.newInstance(hostClass, propertyName.toLowerCase());

        // Assert that the component class is stored under the lower‑cased key
        assertTrue("defaultComponentMap should contain the expected key",
                defaultComponentMap.containsKey(expectedKey));
        assertEquals("Component class stored in defaultComponentMap is incorrect",
                componentClass, defaultComponentMap.get(expectedKey));

        // Assert that the original property name (case‑preserving) maps to the component class
        assertTrue("tagToClassMap should contain the original property name",
                tagToClassMap.containsKey(propertyName));
        assertEquals("Component class stored in tagToClassMap is incorrect",
                componentClass, tagToClassMap.get(propertyName));

        // Additional sanity check: the original case key must NOT be present in defaultComponentMap
        Object wrongCaseKey = ctor.newInstance(hostClass, propertyName); // "MyTag" not lower‑cased
        assertFalse("defaultComponentMap must not contain the original case key",
                defaultComponentMap.containsKey(wrongCaseKey));
    }
}
