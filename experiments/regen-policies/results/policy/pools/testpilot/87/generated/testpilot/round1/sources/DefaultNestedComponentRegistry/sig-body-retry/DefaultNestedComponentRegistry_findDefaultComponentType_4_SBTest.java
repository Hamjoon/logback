package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_findDefaultComponentType_4_SBTest {

    @Test
    public void testFindDefaultComponentType() {
        // Create the registry under test
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Host class hierarchy
        class BaseHost {}
        class SubHost extends BaseHost {}

        // Dummy component classes
        class ComponentA {}
        class ComponentB {}

        // Register a default component for BaseHost under the property name "myComponent"
        // (the correct API method is addDefaultComponent, not registerDefaultComponent)
        registry.addDefaultComponent(BaseHost.class, "myComponent", ComponentA.class);

        // -----------------------------------------------------------------
        // 1. Direct lookup on the exact host class (case‑insensitive)
        // -----------------------------------------------------------------
        assertEquals("Exact host, lower‑case property",
                ComponentA.class,
                registry.findDefaultComponentType(BaseHost.class, "myComponent"));
        assertEquals("Exact host, upper‑case property",
                ComponentA.class,
                registry.findDefaultComponentType(BaseHost.class, "MYCOMPONENT"));
        assertEquals("Exact host, mixed‑case property",
                ComponentA.class,
                registry.findDefaultComponentType(BaseHost.class, "MyComponent"));

        // -----------------------------------------------------------------
        // 2. Inherited lookup – SubHost should inherit the mapping from BaseHost
        // -----------------------------------------------------------------
        assertEquals("Inherited host, lower‑case property",
                ComponentA.class,
                registry.findDefaultComponentType(SubHost.class, "myComponent"));
        assertEquals("Inherited host, mixed‑case property",
                ComponentA.class,
                registry.findDefaultComponentType(SubHost.class, "MyComponent"));

        // -----------------------------------------------------------------
        // 3. Property not registered – should return null
        // -----------------------------------------------------------------
        assertNull("Unregistered property returns null",
                registry.findDefaultComponentType(BaseHost.class, "unknownProperty"));
        assertNull("Unregistered property on subclass also returns null",
                registry.findDefaultComponentType(SubHost.class, "unknownProperty"));
    }
}
