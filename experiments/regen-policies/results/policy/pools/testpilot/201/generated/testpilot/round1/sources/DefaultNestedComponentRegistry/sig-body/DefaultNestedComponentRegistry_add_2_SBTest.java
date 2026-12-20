package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_add_2_SBTest {

    @Test
    public void testAdd() throws Exception {
        // Arrange
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        Class<?> hostClass = String.class;
        String propertyName = "MyProp";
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

        // Build the expected key (host class + lower‑cased property name)
        Class<?> keyClass = Class.forName(
                "ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry$HostClassAndPropertyDouble");
        Constructor<?> ctor = keyClass.getDeclaredConstructor(Class.class, String.class);
        ctor.setAccessible(true);
        Object expectedKey = ctor.newInstance(hostClass, propertyName.toLowerCase());

        // Assert that the defaultComponentMap contains the expected entry
        assertTrue("defaultComponentMap should contain the generated key", defaultComponentMap.containsKey(expectedKey));
        assertEquals("defaultComponentMap should map to the component class",
                componentClass, defaultComponentMap.get(expectedKey));

        // Assert that the tagToClassMap contains the original (case‑preserving) property name
        assertTrue("tagToClassMap should contain the original property name", tagToClassMap.containsKey(propertyName));
        assertEquals("tagToClassMap should map to the component class",
                componentClass, tagToClassMap.get(propertyName));
    }
}
