package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_add_2_STest {

    @Test
    public void testAdd() {
        // Arrange: create a fresh registry and define test data
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        Class<?> hostClass = String.class;          // arbitrary host class
        String propertyName = "myNestedComponent";  // arbitrary property name
        Class<?> componentClass = Integer.class;     // arbitrary component class

        // Act: register the nested component
        registry.add(hostClass, propertyName, componentClass);

        // Assert: the registry should return the component class for the given host and property
        Class<?> retrieved = registry.getComponentClass(hostClass, propertyName);
        assertEquals("The component class retrieved from the registry should match the one added.",
                     componentClass, retrieved);
    }
}
