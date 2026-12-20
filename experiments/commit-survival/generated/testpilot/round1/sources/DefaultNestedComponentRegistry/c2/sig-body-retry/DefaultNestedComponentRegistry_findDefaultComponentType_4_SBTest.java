package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_findDefaultComponentType_4_SBTest {

    @Test
    public void testFindDefaultComponentType() throws Exception {
        // Arrange: create a registry and some test classes
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        class Component {}
        class HostBase {}
        class HostSub extends HostBase {}

        // Register a default component for HostBase under the property name "myComponent"
        // Use reflection because the registerDefaultComponent method may not be public in the
        // version of Logback used for the test.
        Method registerMethod = DefaultNestedComponentRegistry.class
                .getDeclaredMethod("registerDefaultComponent", Class.class, String.class, Class.class);
        registerMethod.setAccessible(true);
        registerMethod.invoke(registry, HostBase.class, "myComponent", Component.class);

        // Act & Assert: direct lookup on the host class
        Class<?> direct = registry.findDefaultComponentType(HostBase.class, "myComponent");
        assertEquals("Direct lookup should return the registered component class",
                Component.class, direct);

        // Act & Assert: property name lookup is case‑insensitive
        Class<?> caseInsensitive = registry.findDefaultComponentType(HostBase.class, "MYCOMPONENT");
        assertEquals("Lookup should be case‑insensitive",
                Component.class, caseInsensitive);

        // Act & Assert: subclass should inherit the mapping from its superclass
        Class<?> inherited = registry.findDefaultComponentType(HostSub.class, "myComponent");
        assertEquals("Subclass should inherit the default component mapping",
                Component.class, inherited);

        // Act & Assert: unknown property name returns null
        Class<?> unknown = registry.findDefaultComponentType(HostBase.class, "unknownProperty");
        assertNull("Unknown property name should yield null", unknown);
    }
}
