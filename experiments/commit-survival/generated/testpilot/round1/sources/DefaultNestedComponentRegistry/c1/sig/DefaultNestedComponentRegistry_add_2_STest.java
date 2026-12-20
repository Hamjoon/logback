package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_add_2_STest {

    @Test
    public void testAdd() {
        // Arrange
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        Class<?> hostClass = String.class;
        String propertyName = "myNested";
        Class<?> componentClass = Integer.class;

        // Pre‑condition: no component registered yet
        assertNull("Component should not be registered before add()", registry.getComponentClass(hostClass, propertyName));

        // Act: add a mapping
        registry.add(hostClass, propertyName, componentClass);

        // Assert: the mapping is now present
        assertEquals("Component class should be returned after registration",
                componentClass, registry.getComponentClass(hostClass, propertyName));

        // Act & Assert: adding the same property for the same host must fail
        try {
            registry.add(hostClass, propertyName, Double.class);
            fail("Expected IllegalArgumentException when adding a duplicate nested component registration");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
