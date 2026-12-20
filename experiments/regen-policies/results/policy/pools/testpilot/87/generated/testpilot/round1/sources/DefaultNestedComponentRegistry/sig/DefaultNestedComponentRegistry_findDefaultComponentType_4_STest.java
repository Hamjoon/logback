package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_findDefaultComponentType_4_STest {

    @Test
    public void testFindDefaultComponentType() {
        // Create a fresh registry instance
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Register a default component for a specific host class / property name pair
        registry.addDefaultComponent(TestHost.class, "myProp", TestComponent.class);

        // Positive case: the registered mapping must be returned
        Class<?> found = registry.findDefaultComponentType(TestHost.class, "myProp");
        assertEquals("The registry should return the component class that was registered",
                TestComponent.class, found);

        // Negative case 1: same host, unknown property → null
        assertNull("Unknown property name should yield null",
                registry.findDefaultComponentType(TestHost.class, "unknownProp"));

        // Negative case 2: unknown host, same property → null
        assertNull("Unknown host class should yield null",
                registry.findDefaultComponentType(OtherHost.class, "myProp"));
    }

    // Dummy host class used for registration
    public static class TestHost {}

    // Dummy component class that should be returned by the registry
    public static class TestComponent {}

    // Another dummy host class to test negative look‑ups
    public static class OtherHost {}
}
