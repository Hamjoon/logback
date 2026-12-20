package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;

/**
 * Tests for {@link DefaultNestedComponentRegistry#findDefaultComponentType(Class, String)}.
 */
public class DefaultNestedComponentRegistry_findDefaultComponentType_4_SBTest {

    // Simple host hierarchy
    static class BaseHost {}
    static class DerivedHost extends BaseHost {}

    // Dummy component classes
    static class MyComponent {}
    static class OtherComponent {}

    @Test
    public void testFindDefaultComponentType() throws Exception {
        // Arrange: create a registry and register a default component for the base host
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Use reflection to invoke the (possibly non‑public) registration method
        Method registerMethod = DefaultNestedComponentRegistry.class
                .getDeclaredMethod("registerDefaultComponent", Class.class, String.class, Class.class);
        registerMethod.setAccessible(true);
        registerMethod.invoke(registry, BaseHost.class, "myProp", MyComponent.class);
        registerMethod.invoke(registry, BaseHost.class, "otherProp", OtherComponent.class);

        // Act & Assert: property name lookup should be case‑insensitive and should walk the class hierarchy
        Class<?> result1 = registry.findDefaultComponentType(DerivedHost.class, "MYPROP");
        assertThat("Component type should be MyComponent for property 'MYPROP' on DerivedHost",
                result1, Matchers.sameInstance(MyComponent.class));

        // Act & Assert: exact case match also works
        Class<?> result2 = registry.findDefaultComponentType(DerivedHost.class, "myprop");
        assertThat("Component type should be MyComponent for property 'myprop' on DerivedHost",
                result2, Matchers.sameInstance(MyComponent.class));

        // Act & Assert: different property returns its own component
        Class<?> result3 = registry.findDefaultComponentType(DerivedHost.class, "otherprop");
        assertThat("Component type should be OtherComponent for property 'otherprop' on DerivedHost",
                result3, Matchers.sameInstance(OtherComponent.class));

        // Act & Assert: unknown property yields null
        Class<?> result4 = registry.findDefaultComponentType(DerivedHost.class, "unknown");
        assertNull("Unknown property should return null", result4);

        // Act & Assert: lookup on a class with no registration in its hierarchy returns null
        class UnrelatedHost {}
        Class<?> result5 = registry.findDefaultComponentType(UnrelatedHost.class, "myprop");
        assertNull("Lookup on unrelated host class should return null", result5);
    }
}
