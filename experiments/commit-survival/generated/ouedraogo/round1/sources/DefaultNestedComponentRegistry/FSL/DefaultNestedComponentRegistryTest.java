package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultNestedComponentRegistryTest {

    // Simple component classes used as values in the registry
    public static class ComponentA {}
    public static class ComponentB {}

    // Host class hierarchy for inheritance tests
    public static class BaseHost {}
    public static class SubHost extends BaseHost {}
    public static class UnrelatedHost {}

    /**
     * Verify that {@code add} stores entries correctly and that {@code findDefaultComponentTypeByTag}
     * returns the canonical name of the component class. Also confirms that tag lookup is case‑sensitive.
     */
    @Test
    public void testAddAndFindByTag() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        registry.add(BaseHost.class, "myTag", ComponentA.class);

        // Exact tag name works
        String canonicalName = registry.findDefaultComponentTypeByTag("myTag");
        assertEquals(ComponentA.class.getCanonicalName(), canonicalName);

        // Different case does NOT match (tag map is case‑sensitive)
        assertNull(registry.findDefaultComponentTypeByTag("MYTAG"));
        assertNull(registry.findDefaultComponentTypeByTag("MyTag"));
    }

    /**
     * Verify that {@code findDefaultComponentType} performs a case‑insensitive lookup on the property name,
     * and walks the class hierarchy until a matching entry is found.
     */
    @Test
    public void testFindByHostClassAndPropertyName_InheritanceAndCaseInsensitivity() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Register component for BaseHost with mixed‑case property name
        registry.add(BaseHost.class, "MyProp", ComponentA.class);

        // Lookup from SubHost using different case variations
        Class<?> result1 = registry.findDefaultComponentType(SubHost.class, "myprop");
        Class<?> result2 = registry.findDefaultComponentType(SubHost.class, "MYPROP");
        Class<?> result3 = registry.findDefaultComponentType(SubHost.class, "MyPrOp");

        assertEquals(ComponentA.class, result1);
        assertEquals(ComponentA.class, result2);
        assertEquals(ComponentA.class, result3);
    }

    /**
     * Verify that a lookup that cannot be satisfied returns {@code null}.
     */
    @Test
    public void testFindDefaultComponentType_NotFound() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // No entries added – any lookup should return null
        assertNull(registry.findDefaultComponentType(BaseHost.class, "anyProp"));
        assertNull(registry.findDefaultComponentType(UnrelatedHost.class, "myprop"));
    }

    /**
     * Verify that {@code duplicate} merges the contents of another registry.
     * The method should copy both the host/property map and the tag map.
     * When a key exists in both registries, the value from the duplicated registry overwrites the original.
     */
    @Test
    public void testDuplicateMergesMaps() {
        DefaultNestedComponentRegistry original = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry toDuplicate = new DefaultNestedComponentRegistry();

        // Original registry: one entry
        original.add(BaseHost.class, "tag1", ComponentA.class);
        original.add(SubHost.class, "prop1", ComponentA.class); // also populates tag map with "prop1"

        // Duplicate registry: two entries, one overlapping tag name
        toDuplicate.add(BaseHost.class, "tag2", ComponentB.class);
        toDuplicate.add(BaseHost.class, "tag1", ComponentB.class); // same tag as original, different component

        // Perform duplication
        original.duplicate(toDuplicate);

        // Verify that original now contains entries from both registries
        // tag1 should now refer to ComponentB (overwritten)
        assertEquals(ComponentB.class.getCanonicalName(),
                original.findDefaultComponentTypeByTag("tag1"));
        // tag2 should be present
        assertEquals(ComponentB.class.getCanonicalName(),
                original.findDefaultComponentTypeByTag("tag2"));
        // property lookup for SubHost.prop1 should still be ComponentA
        assertEquals(ComponentA.class,
                original.findDefaultComponentType(SubHost.class, "prop1"));
        // property lookup for BaseHost.tag2 (using tag name as property) should be ComponentB
        assertEquals(ComponentB.class,
                original.findDefaultComponentType(BaseHost.class, "tag2"));
    }

    /**
     * Verify that the internal map for host/property pairs treats the property name as case‑insensitive
     * by storing the lower‑cased version during {@code add} and also lower‑casing during lookup.
     */
    @Test
    public void testPropertyNameCaseNormalization() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Add using upper‑case property name
        registry.add(BaseHost.class, "UPPERCASE", ComponentA.class);

        // Lookup using lower‑case name should succeed
        Class<?> found = registry.findDefaultComponentType(BaseHost.class, "uppercase");
        assertEquals(ComponentA.class, found);
    }

    /**
     * Verify that looking up a tag that has never been added returns {@code null}.
     */
    @Test
    public void testFindDefaultComponentTypeByTag_NotFound() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        assertNull(registry.findDefaultComponentTypeByTag("nonexistent"));
    }
}
