package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link DefaultNestedComponentRegistry#duplicate(DefaultNestedComponentRegistry)}.
 */
public class DefaultNestedComponentRegistry_duplicate_1_STest {

    // Simple dummy component classes used for registration
    public static class ComponentA {}
    public static class ComponentB {}

    @Test
    public void testDuplicate() {
        // Create two independent registries
        DefaultNestedComponentRegistry registry1 = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry registry2 = new DefaultNestedComponentRegistry();

        // Register distinct components in each registry
        registry1.register("compA", ComponentA.class);
        registry2.register("compB", ComponentB.class);

        // Verify initial state
        assertEquals(ComponentA.class, registry1.getComponentClass("compA"));
        assertNull(registry1.getComponentClass("compB"));
        assertEquals(ComponentB.class, registry2.getComponentClass("compB"));
        assertNull(registry2.getComponentClass("compA"));

        // Perform the duplicate (merge) operation
        registry1.duplicate(registry2);

        // After duplication, registry1 should contain both components
        assertEquals(ComponentA.class, registry1.getComponentClass("compA"));
        assertEquals(ComponentB.class, registry1.getComponentClass("compB"));

        // registry2 must remain unchanged
        assertEquals(ComponentB.class, registry2.getComponentClass("compB"));
        assertNull(registry2.getComponentClass("compA"));
    }
}
