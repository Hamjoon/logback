package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_add_2_SBTest {

    @Test
    public void testAdd() {
        // Arrange
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        Class<?> hostClass = String.class;          // arbitrary host class
        Class<?> componentClass = Integer.class;    // arbitrary component class
        String propertyName = "MyProp";

        // Act
        registry.add(hostClass, propertyName, componentClass);

        // Assert – lookup by host class + property name (case‑insensitive, because the key is stored lower‑cased)
        assertEquals("Component class should be returned for the exact property name",
                componentClass, registry.getComponentClass(hostClass, propertyName));
        assertEquals("Component class should be returned for a lower‑cased property name",
                componentClass, registry.getComponentClass(hostClass, propertyName.toLowerCase()));

        // Assert – lookup by tag name (exact case, because tagToClassMap stores the original name)
        assertEquals("Component class should be returned for the original tag name",
                componentClass, registry.getComponentClass(propertyName));
        assertNull("Different case tag name should not be found in tagToClassMap",
                registry.getComponentClass(propertyName.toLowerCase()));
    }
}
