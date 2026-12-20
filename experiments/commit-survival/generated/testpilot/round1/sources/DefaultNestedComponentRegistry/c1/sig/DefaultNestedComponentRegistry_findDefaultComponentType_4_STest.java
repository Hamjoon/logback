package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_findDefaultComponentType_4_STest {

    // Simple dummy host class used only for this test
    public static class DummyHost {}

    // Simple dummy component class that will be registered as the default for DummyHost
    public static class DummyComponent {}

    @Test
    public void testFindDefaultComponentType() {
        // Obtain the singleton registry instance (the field is package‑private but we are in the same package)
        DefaultNestedComponentRegistry registry = DefaultNestedComponentRegistry.INSTANCE;

        // Register a default component type for the dummy host/property pair
        registry.registerDefaultComponentType(DummyHost.class, "myComponent", DummyComponent.class);

        // The registry should now return the registered component class
        Class<?> found = registry.findDefaultComponentType(DummyHost.class, "myComponent");
        assertSame("The registry should return the component class that was registered",
                DummyComponent.class, found);

        // Querying with an unknown property name must yield null
        assertNull("Unknown property names should return null",
                registry.findDefaultComponentType(DummyHost.class, "unknownProperty"));

        // Querying with a host class that has no registration must also yield null
        assertNull("Unregistered host classes should return null",
                registry.findDefaultComponentType(String.class, "myComponent"));
    }
}
