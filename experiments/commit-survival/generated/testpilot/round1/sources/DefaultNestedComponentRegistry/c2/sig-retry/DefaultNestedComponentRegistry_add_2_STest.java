package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.NestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_add_2_STest {

    // Dummy host and component classes used for registration
    static class Host {}
    static class Component {}

    @Test
    public void testAdd() {
        // Use the interface type so that the public API is exercised
        NestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        Class<?> hostClass = Host.class;
        Class<?> componentClass = Component.class;
        String propertyName = "myComponent";

        // First registration must succeed
        registry.add(hostClass, propertyName, componentClass);

        // Verify that the component class can be retrieved correctly
        Class<?> retrieved = registry.getComponentClass(hostClass, propertyName);
        assertSame(
                "The retrieved component class should be the one that was registered",
                componentClass,
                retrieved
        );

        // Registering the same (host, property) pair again must fail
        try {
            registry.add(hostClass, propertyName, componentClass);
            fail("Expected IllegalArgumentException when adding a duplicate nested component registration");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
