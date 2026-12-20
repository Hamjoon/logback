package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultNestedComponentRegistryTest {

    /* Dummy host and component classes used only for testing */
    public static class HostA {}
    public static class HostB {}
    public static class SuperHost {}
    public static class SubHost extends SuperHost {}
    public static class ComponentX {}
    public static class ComponentY {}

    /**
     * Test that a component added via {@code add} can be retrieved by tag name.
     */
    @Test
    public void testAddAndFindByTag() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(HostA.class, "myTag", ComponentX.class);

        String result = registry.findDefaultComponentTypeByTag("myTag");
        assertEquals(ComponentX.class.getCanonicalName(), result);
    }

    /**
     * Test that {@code findDefaultComponentTypeByTag} is case‑sensitive (the
     * underlying map stores the original tag string).
     */
    @Test
    public void testFindByTagCaseSensitive() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(HostA.class, "MyTag", ComponentX.class);

        assertNull(registry.findDefaultComponentTypeByTag("mytag"));
        assertNull(registry.findDefaultComponentTypeByTag("MYTAG"));
        assertEquals(ComponentX.class.getCanonicalName(),
                     registry.findDefaultComponentTypeByTag("MyTag"));
    }

    /**
     * Test that a component added via {@code add} can be retrieved by host class
     * and property name (case‑insensitive).
     */
    @Test
    public void testAddAndFindByHostClassAndProperty() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(HostA.class, "myProp", ComponentX.class);

        Class<?> found = registry.findDefaultComponentType(HostA.class, "myProp");
        assertEquals(ComponentX.class, found);
    }

    /**
     * Verify that property names are treated case‑insensitively when looking up
     * by host class.
     */
    @Test
    public void testPropertyNameCaseInsensitive() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(HostA.class, "MyProp", ComponentX.class);

        assertEquals(ComponentX.class,
                     registry.findDefaultComponentType(HostA.class, "myprop"));
        assertEquals(ComponentX.class,
                     registry.findDefaultComponentType(HostA.class, "MYPROP"));
    }

    /**
     * Verify that lookup walks the class hierarchy: a mapping registered for a
     * superclass is found when querying a subclass.
     */
    @Test
    public void testInheritanceLookup() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(SuperHost.class, "inheritedProp", ComponentX.class);

        Class<?> found = registry.findDefaultComponentType(SubHost.class, "inheritedProp");
        assertEquals(ComponentX.class, found);
    }

    /**
     * Test that {@code duplicate} merges entries from another registry and that
     * entries from the source registry overwrite existing ones with the same key.
     */
    @Test
    public void testDuplicateMergesAndOverrides() {
        DefaultNestedComponentRegistry base = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry other = new DefaultNestedComponentRegistry();

        // base registry entry
        base.add(HostA.class, "prop", ComponentX.class);
        // other registry entries
        other.add(HostA.class, "prop", ComponentY.class); // same key, different component
        other.add(HostB.class, "otherProp", ComponentX.class); // new key

        base.duplicate(other);

        // The entry from 'other' must have overridden the original one
        assertEquals(ComponentY.class,
                     base.findDefaultComponentType(HostA.class, "prop"));
        // New entry from 'other' must be present
        assertEquals(ComponentX.class,
                     base.findDefaultComponentType(HostB.class, "otherProp"));
        // Tag based lookup should also reflect the overridden value
        assertEquals(ComponentY.class.getCanonicalName(),
                     base.findDefaultComponentTypeByTag("prop"));
    }

    /**
     * Verify that a missing tag returns {@code null}.
     */
    @Test
    public void testFindByTagNotFoundReturnsNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        assertNull(registry.findDefaultComponentTypeByTag("nonexistent"));
    }

    /**
     * Verify that a missing host‑class/property combination returns {@code null}.
     */
    @Test
    public void testFindByHostClassAndPropertyNotFoundReturnsNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        assertNull(registry.findDefaultComponentType(HostA.class, "unknown"));
    }

    /**
     * Verify that calling {@code findDefaultComponentType} with a {@code null}
     * host class returns {@code null} rather than throwing an exception.
     */
    @Test
    public void testFindByNullHostClassReturnsNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        assertNull(registry.findDefaultComponentType(null, "any"));
    }

    /**
     * Verify that passing {@code null} as the tag name to
     * {@code findDefaultComponentTypeByTag} safely returns {@code null}.
     */
    @Test
    public void testFindByTagNullReturnsNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        assertNull(registry.findDefaultComponentTypeByTag(null));
    }

    /**
     * Verify that {@code add} throws {@link NullPointerException} when any
     * argument is {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void testAddNullHostClass() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(null, "prop", ComponentX.class);
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullPropertyName() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(HostA.class, null, ComponentX.class);
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullComponentClass() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(HostA.class, "prop", null);
    }

    /**
     * Verify that {@code duplicate} throws {@link NullPointerException} when the
     * argument is {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void testDuplicateNullArgument() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.duplicate(null);
    }
}
