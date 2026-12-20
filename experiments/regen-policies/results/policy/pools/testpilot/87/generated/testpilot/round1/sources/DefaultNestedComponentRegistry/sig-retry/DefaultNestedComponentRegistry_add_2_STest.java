package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_add_2_STest {

    @Test
    public void testAdd() throws Exception {
        // Arrange: create a fresh registry and define test data
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        Class<?> hostClass = String.class;          // arbitrary host class
        String propertyName = "myNestedComponent";  // arbitrary property name
        Class<?> componentClass = Integer.class;    // arbitrary component class

        // Act: register the nested component
        registry.add(hostClass, propertyName, componentClass);

        // Assert: use reflection to inspect the internal registry map
        Field registryField = DefaultNestedComponentRegistry.class.getDeclaredField("registry");
        registryField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Class<?>>> outerMap =
                (Map<Class<?>, Map<String, Class<?>>>) registryField.get(registry);

        Map<String, Class<?>> innerMap = outerMap.get(hostClass);
        assertNotNull("Inner map for the host class should exist", innerMap);

        Class<?> retrieved = innerMap.get(propertyName);
        assertEquals("The component class retrieved from the registry should match the one added.",
                     componentClass, retrieved);
    }
}
