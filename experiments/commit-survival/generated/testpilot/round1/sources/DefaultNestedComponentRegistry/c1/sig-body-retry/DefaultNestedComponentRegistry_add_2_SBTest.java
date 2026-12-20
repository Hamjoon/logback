package ch.qos.logback.core.joran.spi;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_add_2_SBTest {

    /**
     * Helper that makes a private field accessible and returns its value.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access field '" + fieldName + "' on " + target, e);
        }
    }

    @Test
    public void testAdd() {
        // Arrange
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        Class<?> hostClass = String.class;          // arbitrary host class
        Class<?> componentClass = Integer.class;    // arbitrary component class
        String propertyName = "MyProp";

        // Act
        registry.add(hostClass, propertyName, componentClass);

        // -----------------------------------------------------------------
        // Verify the internal maps directly (the public lookup methods are
        // not part of the API in the version we are testing).
        // -----------------------------------------------------------------

        // hostClass → (lower‑cased property name → component class)
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Class<?>>> hostMap =
                getPrivateField(registry, "hostClassToPropertyMap");
        assertNotNull("hostClassToPropertyMap should have been created", hostMap);
        Map<String, Class<?>> propMap = hostMap.get(hostClass);
        assertNotNull("Property map for the host class should exist", propMap);
        assertEquals("Component class should be stored under the lower‑cased property name",
                componentClass, propMap.get(propertyName.toLowerCase()));

        // tag name → component class (original case is preserved)
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> tagMap = getPrivateField(registry, "tagToClassMap");
        assertNotNull("tagToClassMap should have been created", tagMap);
        assertEquals("Component class should be stored under the original tag name",
                componentClass, tagMap.get(propertyName));
        assertNull("Different‑case tag name should not be present in tagToClassMap",
                tagMap.get(propertyName.toLowerCase()));
    }
}
