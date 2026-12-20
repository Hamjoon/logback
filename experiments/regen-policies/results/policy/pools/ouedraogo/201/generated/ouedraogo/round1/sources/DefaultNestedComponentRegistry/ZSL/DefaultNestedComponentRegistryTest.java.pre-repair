package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultNestedComponentRegistryTest {

    /** Simple host class used for registration */
    public static class HostA { }

    /** Subclass of HostA to test inheritance handling */
    public static class HostB extends HostA { }

    /** Another unrelated host class */
    public static class HostC { }

    /** Dummy component classes */
    public static class ComponentX { }
    public static class ComponentY { }

    /**
     * Verify that {@code add} stores the mapping correctly and that
     * {@code findDefaultComponentTypeByTag} returns the canonical name of the
     * component class for the exact tag, while returning {@code null} for
     * unknown tags.
     */
    @Test
    public void testAddAndFindByTag() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        registry.add(HostA.class, "myTag", ComponentX.class);
        // tag lookup is case‑sensitive (original key is stored)
        assertEquals(ComponentX.class.getCanonicalName(),
                registry.findDefaultComponentTypeByTag("myTag"));

        // different case should not be found
        assertNull(registry.findDefaultComponentTypeByTag("MyTag"));
        // unknown tag
        assertNull(registry.findDefaultComponentTypeByTag("unknown"));
    }

    /**
     * Verify that {@code findDefaultComponentType} works with the host class
     * and property name (case‑insensitive) and that it walks the class
     * hierarchy when the mapping is defined on a superclass.
     */
    @Test
    public void testFindByHostAndProperty_WithCaseInsensitiveAndInheritance() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Register mapping for HostA with property "propOne"
        registry.add(HostA.class, "propOne", ComponentX.class);

        // Direct lookup with same case
        assertSame(ComponentX.class,
                registry.findDefaultComponentType(HostA.class, "propOne"));

        // Lookup with different case – method lower‑cases internally
        assertSame(ComponentX.class,
                registry.findDefaultComponentType(HostA.class, "PROPONE"));

        // Subclass HostB should inherit the mapping from HostA
        assertSame(ComponentX.class,
                registry.findDefaultComponentType(HostB.class, "propOne"));

        // Property not registered – should return null
        assertNull(registry.findDefaultComponentType(HostA.class, "nonExisting"));
        // Host class without any registration – should return null
        assertNull(registry.findDefaultComponentType(HostC.class, "propOne"));
    }

    /**
     * Ensure that a later registration for the same host/property pair
     * overwrites the previous component class.
     */
    @Test
    public void testAddOverridesPreviousMapping() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        registry.add(HostA.class, "sharedProp", ComponentX.class);
        assertSame(ComponentX.class,
                registry.findDefaultComponentType(HostA.class, "sharedProp"));

        // Override with a different component class
        registry.add(HostA.class, "sharedProp", ComponentY.class);
        assertSame(ComponentY.class,
                registry.findDefaultComponentType(HostA.class, "sharedProp"));

        // Tag lookup also reflects the latest component
        assertEquals(ComponentY.class.getCanonicalName(),
                registry.findDefaultComponentTypeByTag("sharedProp"));
    }

    /**
     * Test that {@code duplicate} copies both the host/property map and the
     * tag‑to‑class map from another registry.
     */
    @Test
    public void testDuplicateCopiesAllMappings() {
        DefaultNestedComponentRegistry source = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry target = new DefaultNestedComponentRegistry();

        source.add(HostA.class, "tagA", ComponentX.class);
        source.add(HostB.class, "tagB", ComponentY.class);

        // Target initially empty
        assertNull(target.findDefaultComponentTypeByTag("tagA"));
        assertNull(target.findDefaultComponentType(HostA.class, "tagA"));

        // Perform duplication
        target.duplicate(source);

        // All mappings from source must now be visible in target
        assertEquals(ComponentX.class.getCanonicalName(),
                target.findDefaultComponentTypeByTag("tagA"));
        assertEquals(ComponentY.class.getCanonicalName(),
                target.findDefaultComponentTypeByTag("tagB"));

        assertSame(ComponentX.class,
                target.findDefaultComponentType(HostA.class, "tagA"));
        // Inheritance check – mapping was added for HostB, but HostB is a subclass of HostA
        // The duplicate should preserve the exact host class, so lookup for HostA with "tagB"
        // must be null, while lookup for HostB works.
        assertNull(target.findDefaultComponentType(HostA.class, "tagB"));
        assertSame(ComponentY.class,
                target.findDefaultComponentType(HostB.class, "tagB"));
    }

    /**
     * Verify that the internal {@code HostClassAndPropertyDouble} keys are
     * correctly constructed (lower‑casing of the property name) by checking
     * that a lookup succeeds only when the property name matches irrespective
     * of case, but fails when the host class differs.
     */
    @Test
    public void testHostClassAndPropertyKeyBehaviour() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        registry.add(HostA.class, "MixedCaseProp", ComponentX.class);

        // Same host, different case – should succeed
        assertSame(ComponentX.class,
                registry.findDefaultComponentType(HostA.class, "mixedcaseprop"));

        // Different host (subclass) – should also succeed because of inheritance
        assertSame(ComponentX.class,
                registry.findDefaultComponentType(HostB.class, "MIXEDCASEPROP"));

        // Completely unrelated host – should fail
        assertNull(registry.findDefaultComponentType(HostC.class, "MixedCaseProp"));
    }
}
