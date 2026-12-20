package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultNestedComponentRegistryTest {

    // Simple host class hierarchy for testing
    static class BaseHost {}
    static class SubHost extends BaseHost {}
    static class UnrelatedHost {}

    // Dummy component classes
    static class ComponentA {}
    static class ComponentB {}

    /**
     * Verify that {@code add} stores the component class in both maps:
     * - the host‑class/property map uses a lower‑cased property name,
     * - the tag‑to‑class map keeps the original property name (case‑sensitive).
     */
    @Test
    public void testAddAndFindByTagAndHost() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // add with mixed‑case property name
        registry.add(BaseHost.class, "MyProp", ComponentA.class);

        // tag lookup must be case‑sensitive and use the original name
        assertEquals(ComponentA.class.getCanonicalName(),
                registry.findDefaultComponentTypeByTag("MyProp"));
        assertNull(registry.findDefaultComponentTypeByTag("myprop")); // different case → not found

        // host lookup must be case‑insensitive for the property name
        assertEquals(ComponentA.class,
                registry.findDefaultComponentType(BaseHost.class, "myprop"));
        assertEquals(ComponentA.class,
                registry.findDefaultComponentType(BaseHost.class, "MYPROP"));
    }

    /**
     * Ensure that {@code findDefaultComponentType} walks the superclass chain.
     */
    @Test
    public void testFindDefaultComponentTypeSearchesSuperClasses() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Register for the base class only
        registry.add(BaseHost.class, "service", ComponentB.class);

        // Lookup from a subclass with a different case in the property name
        assertEquals(ComponentB.class,
                registry.findDefaultComponentType(SubHost.class, "SERVICE"));
        // Lookup from an unrelated class should return null
        assertNull(registry.findDefaultComponentType(UnrelatedHost.class, "service"));
    }

    /**
     * Verify that {@code duplicate} copies both internal maps correctly
     * and that subsequent modifications to the source registry do not affect
     * the duplicated registry.
     */
    @Test
    public void testDuplicateCreatesIndependentCopy() {
        DefaultNestedComponentRegistry source = new DefaultNestedComponentRegistry();
        source.add(BaseHost.class, "alpha", ComponentA.class);
        source.add(SubHost.class, "beta", ComponentB.class);
        source.add(BaseHost.class, "Gamma", String.class); // use a JDK class for variety

        DefaultNestedComponentRegistry copy = new DefaultNestedComponentRegistry();
        copy.duplicate(source);

        // All entries must be present in the copy
        assertEquals(ComponentA.class,
                copy.findDefaultComponentType(BaseHost.class, "alpha"));
        assertEquals(ComponentB.class,
                copy.findDefaultComponentType(SubHost.class, "beta"));
        assertEquals(String.class.getCanonicalName(),
                copy.findDefaultComponentTypeByTag("Gamma"));

        // Modifying the source after duplication must NOT affect the copy
        source.add(BaseHost.class, "alpha", Integer.class); // overwrite existing entry
        assertEquals(Integer.class,
                source.findDefaultComponentType(BaseHost.class, "alpha"));
        // copy should still have the original ComponentA mapping
        assertEquals(ComponentA.class,
                copy.findDefaultComponentType(BaseHost.class, "alpha"));
    }

    /**
     * Test that {@code findDefaultComponentTypeByTag} returns {@code null}
     * when the tag is not registered.
     */
    @Test
    public void testFindDefaultComponentTypeByTagReturnsNullForMissingTag() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        assertNull(registry.findDefaultComponentTypeByTag("nonexistent"));
    }

    /**
     * Confirm that adding the same host/property combination twice
     * replaces the previous component class (Map semantics).
     */
    @Test
    public void testAddReplacesExistingMapping() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(BaseHost.class, "duplicate", ComponentA.class);
        assertEquals(ComponentA.class,
                registry.findDefaultComponentType(BaseHost.class, "duplicate"));

        // add again with a different component class
        registry.add(BaseHost.class, "duplicate", ComponentB.class);
        assertEquals(ComponentB.class,
                registry.findDefaultComponentType(BaseHost.class, "duplicate"));
    }

    /**
     * Verify that the internal {@code oneShotFind} logic (private) works
     * indirectly via {@code findDefaultComponentType} for exact matches.
     */
    @Test
    public void testOneShotFindViaPublicMethod() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(SubHost.class, "exact", ComponentA.class);

        // Direct match – should not need to climb the superclass chain
        assertEquals(ComponentA.class,
                registry.findDefaultComponentType(SubHost.class, "exact"));
    }

    /**
     * Edge case: passing {@code null} as the host class to {@code findDefaultComponentType}
     * should safely return {@code null} without throwing an exception.
     */
    @Test
    public void testFindDefaultComponentTypeWithNullHost() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // No entry added; invoke with null host
        assertNull(registry.findDefaultComponentType(null, "any"));
    }
}
