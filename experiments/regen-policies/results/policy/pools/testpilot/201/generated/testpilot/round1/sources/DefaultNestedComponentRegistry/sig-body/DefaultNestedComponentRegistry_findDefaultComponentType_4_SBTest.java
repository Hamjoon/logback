package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultNestedComponentRegistry_findDefaultComponentType_4_SBTest {

    // Simple host classes for the test
    static class Parent {}
    static class Child extends Parent {}

    // Dummy component class to be returned by the registry
    static class ComponentA {}

    @Test
    public void testFindDefaultComponentType() {
        // Arrange: create a registry and register a default component for Parent.foo
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.addDefaultComponent(Parent.class, "foo", ComponentA.class);

        // Act & Assert: lookup is case‑insensitive and walks the class hierarchy
        Class<?> found = registry.findDefaultComponentType(Child.class, "FOO");
        assertThat(found, is(ComponentA.class));

        // Act & Assert: unknown property yields null
        assertThat(registry.findDefaultComponentType(Parent.class, "bar"), nullValue());
    }
}
