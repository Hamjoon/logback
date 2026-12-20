package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_add_2_STest {

    @Test
    public void testAdd() throws Exception {
        // Arrange: create a fresh registry and dummy types
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        Class<?> hostClass = Host.class;
        String propertyName = "myComponent";
        Class<?> componentClass = Component.class;

        // Use reflection to obtain the (possibly non‑public) getComponentClass method.
        Method getComponentClassMethod = DefaultNestedComponentRegistry.class
                .getDeclaredMethod("getComponentClass", Class.class, String.class);
        getComponentClassMethod.setAccessible(true);

        // Pre‑condition: the mapping must not exist yet
        Object before = getComponentClassMethod.invoke(registry, hostClass, propertyName);
        assertNull("Mapping should be absent before add()", before);

        // Act: register the nested component
        registry.add(hostClass, propertyName, componentClass);

        // Assert: the registry now returns the correct component class
        Object after = getComponentClassMethod.invoke(registry, hostClass, propertyName);
        assertEquals("Retrieved component class must match the one that was added",
                componentClass, after);
    }

    // Dummy host class used for registration
    static class Host {}

    // Dummy component class used for registration
    static class Component {}
}
