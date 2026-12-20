package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_add_2_STest {

    @Test
    public void testAdd() {
        // Arrange: create a fresh registry and dummy types
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        Class<?> hostClass = Host.class;
        String propertyName = "myComponent";
        Class<?> componentClass = Component.class;

        // Pre‑condition: the mapping must not exist yet
        assertNull("Mapping should be absent before add()", registry.getComponentClass(hostClass, propertyName));

        // Act: register the nested component
        registry.add(hostClass, propertyName, componentClass);

        // Assert: the registry now returns the correct component class
        Class<?> retrieved = registry.getComponentClass(hostClass, propertyName);
        assertEquals("Retrieved component class must match the one that was added", componentClass, retrieved);
    }

    // Dummy host class used for registration
    static class Host {}

    // Dummy component class used for registration
    static class Component {}
}
